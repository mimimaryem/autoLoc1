"""Regenerate the Postman collection with Python's standard library."""
import json
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / 'docs/postman'
OUT.mkdir(parents=True, exist_ok=True)

def request(name, method, path, status, body=None, save=None, extra=()):
    scripts = [f'pm.test("Statut {status}", () => pm.response.to.have.status({status}));']
    if save:
        variable, field = save
        scripts.append(f'if (pm.response.code === {status}) pm.collectionVariables.set("{variable}", pm.response.json().{field});')
    if status in (400, 404, 409):
        scripts.append('pm.test("Erreur structuree", () => { const e = pm.response.json(); pm.expect(e).to.have.all.keys("statut", "message", "horodatage"); pm.expect(e.statut).to.eql(pm.response.code); });')
    scripts.extend(extra)
    data = {'method': method, 'header': [], 'url': '{{baseUrl}}/api' + path}
    if body is not None:
        data['header'] = [{'key': 'Content-Type', 'value': 'application/json'}]
        data['body'] = {'mode': 'raw', 'raw': json.dumps(body, ensure_ascii=False, indent=2), 'options': {'raw': {'language': 'json'}}}
    return {'name': name, 'request': data, 'event': [{'listen': 'test', 'script': {'type': 'text/javascript', 'exec': scripts}}]}

bodies = {
    'Agence': {'nom': 'Centre', 'ville': 'Tunis', 'adresse': 'Rue A', 'telephone': '12345678'},
    'Employe': {'nom': 'Ali', 'prenom': 'Sami', 'roleEmploye': 'AGENT'},
    'Vehicule': {'immatriculation': 'TP-{{$timestamp}}', 'marque': 'Renault', 'modele': 'Clio', 'categorie': 'CITADINE', 'tarifJournalier': 90, 'statut': 'DISPONIBLE'},
    'Equipement': {'libelle': 'GPS'},
    'Client': {'nom': 'Ali', 'prenom': 'Sami', 'email': 'atelier@example.com', 'telephone': '12345678', 'numeroPermis': 'P001', 'dateInscription': '2026-11-10'},
    'Reservation': {'dateDebut': '2026-11-10', 'dateFin': '2026-11-12', 'statut': 'CONFIRMEE'},
    'Contrat': {'dateSignature': '2026-11-10', 'montantTotal': 480, 'valide': True},
    'Maintenance': {'dateDebut': '2026-11-10', 'dateFin': '2026-11-12', 'description': 'Vidange'},
}
folders = []
for entity, body in bodies.items():
    route = '/' + entity.lower() + 's'
    field = 'id' + entity
    variable = entity.lower() + 'Id'
    detail = route + '/{{' + variable + '}}'
    folders.append({'name': entity, 'item': [
        request('Creer', 'POST', route, 201, body, (variable, field)),
        request('Lister', 'GET', route, 200),
        request('Consulter', 'GET', detail, 200),
        request('Refuser un identifiant a la creation', 'POST', route, 400, {**body, field: 42}),
        request('Modifier', 'PUT', detail, 200, body),
        request('Supprimer', 'DELETE', detail, 204),
        request('Consulter apres suppression', 'GET', detail, 404),
        request('Modifier apres suppression', 'PUT', detail, 404, body),
        request('Supprimer une ressource absente', 'DELETE', detail, 404),
    ]})

payment = {'montant': 100, 'datePaiement': '2026-11-10', 'modePaiement': 'CARTE'}
contract = '/contrats/{{compositionId}}'
payments = contract + '/paiements'
folders.append({'name': 'Composition Contrat - Paiement', 'item': [
    request('Creer contrat et paiement par cascade', 'POST', '/contrats', 201,
            {**bodies['Contrat'], 'paiements': [payment]}, ('compositionId', 'idContrat'),
            ['pm.collectionVariables.set("nestedPaymentId", pm.response.json().paiements[0].idPaiement);']),
    request('Lire le paiement cree par cascade', 'GET', '/paiements/{{nestedPaymentId}}', 200),
    request('Retirer la liste des paiements', 'PUT', contract, 200, {**bodies['Contrat'], 'paiements': []}),
    request('Verifier orphanRemoval', 'GET', '/paiements/{{nestedPaymentId}}', 404),
    request('Ajouter un paiement au contrat', 'POST', payments, 201, payment, ('paymentId', 'idPaiement')),
    request('Lister les paiements du contrat', 'GET', payments, 200),
    request('Modifier le paiement', 'PUT', payments + '/{{paymentId}}', 200, {**payment, 'montant': 150}),
    request('Retirer le paiement via son contrat', 'DELETE', payments + '/{{paymentId}}', 204),
    request('Verifier la suppression du paiement', 'GET', '/paiements/{{paymentId}}', 404),
    request('Ajouter un paiement pour la cascade REMOVE', 'POST', payments, 201, payment, ('paymentId', 'idPaiement')),
    request('Supprimer le contrat', 'DELETE', contract, 204),
    request('Verifier la cascade REMOVE', 'GET', '/paiements/{{paymentId}}', 404),
]})
folders.append({'name': 'Erreurs et documentation', 'item': [
    request('Corps incomplet', 'POST', '/vehicules', 400, {}),
    request('Identifiant mal forme', 'GET', '/vehicules/abc', 400),
    request('Dates incoherentes', 'POST', '/reservations', 400, {**bodies['Reservation'], 'dateFin': '2026-11-09'}),
    request('OpenAPI', 'GET', '/v3/api-docs', 200, extra=['pm.test("Neuf ressources", () => { const paths = pm.response.json().paths; ["agences","employes","vehicules","equipements","clients","reservations","contrats","paiements","maintenances"].forEach(r => pm.expect(paths).to.have.property("/" + r)); });']),
]})
collection = {'info': {'name': 'AutoLoc - Ateliers 1 a 5', 'schema': 'https://schema.getpostman.com/json/collection/v2.1.0/collection.json', 'description': 'Executer les dossiers dans l ordre sur une base de developpement. Les scenarios suppriment leurs propres ressources.'},
              'variable': [{'key': 'baseUrl', 'value': 'http://localhost:8080'}], 'item': folders}
(OUT / 'AutoLoc.postman_collection.json').write_text(json.dumps(collection, ensure_ascii=False, indent=2), encoding='utf-8')
(OUT / 'local.postman_environment.json').write_text(json.dumps({'name': 'AutoLoc local', 'values': [{'key': 'baseUrl', 'value': 'http://localhost:8080', 'enabled': True}], '_postman_variable_scope': 'environment'}, indent=2), encoding='utf-8')
print(f'{sum(len(folder["item"]) for folder in folders)} Postman requests generated.')
