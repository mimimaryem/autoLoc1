package tn.esprit.autoloc;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AutoLocApiTest {
    @Value("${local.server.port}")
    private int port;
    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api" + path))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode call(String method, String path, String body, int status) throws Exception {
        HttpResponse<String> response = request(method, path, body);
        assertEquals(status, response.statusCode(), method + " " + path + ": " + response.body());
        return response.body().isBlank() ? null : json.readTree(response.body());
    }

    private String vehicle() {
        return """
                {"immatriculation":"%s","marque":"Renault","modele":"Clio",
                 "categorie":"CITADINE","tarifJournalier":90,"statut":"DISPONIBLE"}
                """.formatted(UUID.randomUUID().toString().substring(0, 18));
    }

    private String contract() {
        return "{\"dateSignature\":\"2026-11-10\",\"montantTotal\":480,\"valide\":true}";
    }

    private String payment() {
        return "{\"montant\":100,\"datePaiement\":\"2026-11-10\",\"modePaiement\":\"CARTE\"}";
    }

    @Test
    void crudForAllIndependentResources() throws Exception {
        Map<String, String> bodies = Map.of(
                "Agence", "{\"nom\":\"Centre\",\"ville\":\"Tunis\",\"adresse\":\"Rue A\",\"telephone\":\"12345\"}",
                "Employe", "{\"nom\":\"Ali\",\"prenom\":\"Sami\",\"roleEmploye\":\"AGENT\"}",
                "Vehicule", vehicle(),
                "Equipement", "{\"libelle\":\"GPS\"}",
                "Client", "{\"nom\":\"Ali\",\"prenom\":\"Sami\",\"email\":\"test@example.com\",\"telephone\":\"12345\",\"numeroPermis\":\"P1\",\"dateInscription\":\"2026-11-10\"}",
                "Reservation", "{\"dateDebut\":\"2026-11-10\",\"dateFin\":\"2026-11-12\",\"statut\":\"CONFIRMEE\"}",
                "Contrat", contract(),
                "Maintenance", "{\"dateDebut\":\"2026-11-10\",\"dateFin\":\"2026-11-12\",\"description\":\"Vidange\"}");
        for (var entry : bodies.entrySet()) {
            String route = "/" + entry.getKey().toLowerCase() + "s";
            JsonNode created = call("POST", route, entry.getValue(), 201);
            long id = created.get("id" + entry.getKey()).asLong();
            call("GET", route, null, 200);
            call("GET", route + "/" + id, null, 200);
            call("PUT", route + "/" + id, entry.getValue(), 200);
            call("DELETE", route + "/" + id, null, 204);
            JsonNode absent = call("GET", route + "/" + id, null, 404);
            assertEquals(404, absent.get("statut").asInt());
            assertTrue(absent.has("message") && absent.has("horodatage"));
            call("PUT", route + "/" + id, entry.getValue(), 404);
            call("DELETE", route + "/" + id, null, 404);
            call("POST", route, entry.getValue().replaceFirst("\\{", "{\"id" + entry.getKey() + "\":42,"), 400);
        }
    }

    @Test
    void compositionSupportsNestedCreateUpdateOrphansAndCascade() throws Exception {
        String body = contract().replace("}", ",\"paiements\":[" + payment() + "]}");
        JsonNode created = call("POST", "/contrats", body, 201);
        long id = created.get("idContrat").asLong();
        long paymentId = created.get("paiements").get(0).get("idPaiement").asLong();
        assertFalse(created.get("paiements").get(0).has("contrat"));
        String updatedPayment = payment().replace("{", "{\"idPaiement\":" + paymentId + ",").replace("100", "150");
        JsonNode updated = call("PUT", "/contrats/" + id,
                contract().replace("}", ",\"paiements\":[" + updatedPayment + "]}"), 200);
        assertEquals(150, updated.get("paiements").get(0).get("montant").asInt());
        call("PUT", "/contrats/" + id, contract(), 200);
        call("GET", "/paiements/" + paymentId, null, 404);
        JsonNode next = call("POST", "/contrats/" + id + "/paiements", payment(), 201);
        long nextId = next.get("idPaiement").asLong();
        assertTrue(nextId > 0);
        call("GET", "/paiements/" + nextId, null, 200);
        call("DELETE", "/contrats/" + id, null, 204);
        call("GET", "/paiements/" + nextId, null, 404);
    }

    @Test
    void paymentsCannotBeMovedBetweenContracts() throws Exception {
        long first = call("POST", "/contrats", contract(), 201).get("idContrat").asLong();
        long second = call("POST", "/contrats", contract(), 201).get("idContrat").asLong();
        long id = call("POST", "/contrats/" + first + "/paiements", payment(), 201).get("idPaiement").asLong();
        assertTrue(id > 0);
        call("GET", "/paiements", null, 200);
        call("GET", "/contrats/" + first + "/paiements", null, 200);
        call("PUT", "/contrats/" + first + "/paiements/" + id, payment().replace("100", "200"), 200);
        call("PUT", "/contrats/" + second + "/paiements/" + id, payment(), 404);
        call("DELETE", "/contrats/" + second + "/paiements/" + id, null, 404);
        String stolen = payment().replace("{", "{\"idPaiement\":" + id + ",");
        call("PUT", "/contrats/" + second, contract().replace("}", ",\"paiements\":[" + stolen + "]}"), 400);
        call("DELETE", "/contrats/" + first + "/paiements/" + id, null, 204);
        call("GET", "/paiements/" + id, null, 404);
    }

    @Test
    void linkedGraphSerializesAndForeignKeysAreResolved() throws Exception {
        long agencyId = call("POST", "/agences", "{\"nom\":\"Nord\",\"ville\":\"Tunis\",\"adresse\":\"Rue B\",\"telephone\":\"123\"}", 201).get("idAgence").asLong();
        long equipmentId = call("POST", "/equipements", "{\"libelle\":\"Climatisation\"}", 201).get("idEquipement").asLong();
        String linkedVehicle = vehicle().replace("}", ",\"agence\":{\"idAgence\":" + agencyId + "},\"equipements\":[{\"idEquipement\":" + equipmentId + "}]}");
        long vehicleId = call("POST", "/vehicules", linkedVehicle, 201).get("idVehicule").asLong();
        JsonNode read = call("GET", "/vehicules/" + vehicleId, null, 200);
        assertEquals(agencyId, read.get("agence").get("idAgence").asLong());
        assertFalse(read.get("agence").has("vehicules"));
        assertFalse(read.get("equipements").get(0).has("vehicules"));
        long clientId = call("POST", "/clients", "{\"nom\":\"Test\",\"prenom\":\"Client\",\"email\":\"test@example.com\",\"telephone\":\"123\",\"numeroPermis\":\"P2\",\"dateInscription\":\"2026-11-10\"}", 201).get("idClient").asLong();
        String reservation = "{\"dateDebut\":\"2026-11-10\",\"dateFin\":\"2026-11-12\",\"statut\":\"CONFIRMEE\",\"client\":{\"idClient\":" + clientId + "},\"vehicule\":{\"idVehicule\":" + vehicleId + "}}";
        long reservationId = call("POST", "/reservations", reservation, 201).get("idReservation").asLong();
        long contractId = call("POST", "/contrats", contract().replace("}", ",\"reservation\":{\"idReservation\":" + reservationId + "}}"), 201).get("idContrat").asLong();
        call("GET", "/contrats/" + contractId, null, 200);
        JsonNode booking = call("GET", "/reservations/" + reservationId, null, 200);
        assertEquals(clientId, booking.get("client").get("idClient").asLong());
        assertFalse(booking.has("contrat"));
        call("DELETE", "/agences/" + agencyId, null, 409);
        call("POST", "/vehicules", vehicle().replace("}", ",\"agence\":{\"idAgence\":99999999}}"), 404);
        call("POST", "/vehicules", vehicle().replace("}", ",\"agence\":{}}"), 400);
    }

    @Test
    void invalidRequestsAndBatchRollback() throws Exception {
        call("POST", "/vehicules", "{}", 400);
        call("POST", "/vehicules", "{broken", 400);
        call("GET", "/vehicules/abc", null, 400);
        call("POST", "/vehicules", vehicle().replace("CITADINE", "UNKNOWN"), 400);
        call("POST", "/vehicules", vehicle().replace(":90", ":-1"), 400);
        call("POST", "/reservations", "{\"dateDebut\":\"2026-11-12\",\"dateFin\":\"2026-11-10\",\"statut\":\"CONFIRMEE\"}", 400);
        int before = call("GET", "/vehicules", null, 200).size();
        call("POST", "/vehicules/batch", "[" + vehicle() + ",{}]", 400);
        assertEquals(before, call("GET", "/vehicules", null, 200).size());
        JsonNode batch = call("POST", "/vehicules/batch", "[" + vehicle() + "," + vehicle() + "]", 201);
        assertEquals(2, batch.size());
        long id = batch.get(0).get("idVehicule").asLong();
        call("PUT", "/vehicules/" + id, vehicle().replace("{", "{\"idVehicule\":9999999,"), 400);
        call("DELETE", "/vehicules?idVehicule=" + id, null, 204);
    }

    @Test
    void swaggerDescribesAllResources() throws Exception {
        JsonNode spec = call("GET", "/v3/api-docs", null, 200);
        for (String resource : new String[]{"agences", "employes", "vehicules", "equipements", "clients", "reservations", "contrats", "paiements", "maintenances"}) {
            assertTrue(spec.get("paths").has("/" + resource), resource);
        }
        assertEquals(200, request("GET", "/swagger-ui/index.html", null).statusCode());
    }

    @Test
    void affectationServicesReturnDtos() throws Exception {
        String uid = UUID.randomUUID().toString().substring(0, 8);
        JsonNode vehicule = call("POST", "/vehicules", vehicle(), 201);
        long idVehicule = vehicule.get("idVehicule").asLong();
        String immat = vehicule.get("immatriculation").asString();
        long idClient = call("POST", "/clients", "{\"nom\":\"N" + uid + "\",\"prenom\":\"P\",\"email\":\"a@b.tn\","
                + "\"telephone\":\"123\",\"numeroPermis\":\"X1\",\"dateInscription\":\"2026-01-01\"}", 201)
                .get("idClient").asLong();

        JsonNode created = call("POST", "/affectations/reservations-avec-contrat", "{\"dateDebut\":\"2031-01-01\","
                + "\"dateFin\":\"2031-01-04\",\"idClient\":" + idClient + ",\"idVehicule\":" + idVehicule + "}", 201);
        assertEquals(idClient, created.get("idClient").asLong());
        assertFalse(created.get("idContrat").isNull());

        long idReservation = call("POST", "/reservations", "{\"dateDebut\":\"2032-01-01\",\"dateFin\":\"2032-01-02\","
                + "\"statut\":\"EN_ATTENTE\"}", 201).get("idReservation").asLong();
        JsonNode affected = call("PUT", "/affectations/reservations/" + idReservation + "/client?nom=N" + uid + "&prenom=P", null, 200);
        assertEquals(idClient, affected.get("idClient").asLong());

        long idEquip = call("POST", "/equipements", "{\"libelle\":\"GPS" + uid + "\"}", 201).get("idEquipement").asLong();
        JsonNode withEquip = call("PUT", "/affectations/vehicules/" + idVehicule + "/equipements/" + idEquip, null, 200);
        assertEquals("GPS" + uid, withEquip.get("equipements").get(0).asString());

        call("POST", "/maintenances", "{\"dateDebut\":\"2031-02-01\",\"dateFin\":\"2031-02-02\",\"description\":\"Vidange" + uid + "\"}", 201);
        JsonNode withMaint = call("PUT", "/affectations/vehicules/maintenance?description=Vidange" + uid + "&immatriculation=" + immat, null, 200);
        assertEquals("Vidange" + uid, withMaint.get("maintenances").get(0).asString());

        call("POST", "/contrats", "{\"dateSignature\":\"2033-05-05\",\"montantTotal\":100,\"valide\":true}", 201);
        long idRes2 = call("POST", "/reservations", "{\"dateDebut\":\"2033-06-01\",\"dateFin\":\"2033-06-03\","
                + "\"statut\":\"EN_ATTENTE\"}", 201).get("idReservation").asLong();
        JsonNode contrat = call("PUT", "/affectations/contrats/reservation?dateSignature=2033-05-05&dateDebut=2033-06-01&dateFin=2033-06-03", null, 200);
        assertEquals(idRes2, contrat.get("idReservation").asLong());
    }
}
