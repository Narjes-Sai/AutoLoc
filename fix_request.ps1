$content = '$kind: http-request
url: ''{{baseUrl}}/api/affectations/reservations-avec-contrat''
method: POST
body:
  type: json
  content: |-
    {
      "dateDebut": "2026-12-15",
      "dateFin": "2026-12-20",
      "idClient": 1,
      "idVehicule": 1,
      "dateSignature": "2026-11-25"
    }
order: 5000
'

[System.IO.File]::WriteAllText(
    'C:/Users/LENOVO/IdeaProjects/autoloc-api/postman/collections/AutoLoc/Affectations/Créer réservation + contrat.request.yaml',
    $content,
    [System.Text.Encoding]::UTF8
)
Write-Host "Fichier écrit avec succès."
