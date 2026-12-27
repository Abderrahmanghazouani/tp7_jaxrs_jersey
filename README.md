# TP 7 : JAX-RS / Jersey – API REST bancaire (JSON & XML)

Microservice **Spring Boot + Jersey (JAX-RS)** qui expose un CRUD sur des comptes bancaires stockés dans une base **H2 en mémoire**. Chaque endpoint répond en **JSON ou en XML** selon l'en-tête `Accept`.

| | |
|---|---|
| Stack | Spring Boot 3.3.5, Jersey 3.1 (JAX-RS), Spring Data JPA, H2, Lombok, JAXB |
| Port | **8085** (l'énoncé utilise 8082, déjà occupé sur ma machine par un autre microservice) |
| Base | `jdbc:h2:mem:banque`, console sur `/h2-console` |
| Lancement | double-clic sur `run.bat`, ou `mvn spring-boot:run` |

## Structure
```
src/main/java/ma/rest/spring/
├── MsBanqueApplication.java        # main + CommandLineRunner (3 comptes de test)
├── entities/Compte.java            # @Entity + @XmlRootElement
├── entities/TypeCompte.java        # enum COURANT / EPARGNE
├── repositories/CompteRepository.java   # JpaRepository<Compte, Long>
├── config/MyConfig.java            # ResourceConfig : enregistre la ressource Jersey
└── api/CompteRestJaxRSAPI.java     # @Path("/banque") : GET / POST / PUT / DELETE
```

## Étapes réalisées
1. **Projet Spring Boot**, avec les dépendances Web, Data JPA, H2, Jersey et Lombok.
2. **H2** : `spring.datasource.url=jdbc:h2:mem:banque` et la console H2 activée.
3. **Entité `Compte`** : `id` (IDENTITY), `solde`, `dateCreation` (`@Temporal(DATE)`), `type` (`@Enumerated`).
4. **Enum `TypeCompte`** : `COURANT` et `EPARGNE`.
5. **`CompteRepository`** : il hérite de `JpaRepository`, donc `findAll`, `findById`, `save` et `deleteById` sont fournis.
6. **Données initiales** : un `CommandLineRunner` crée 3 comptes avec un solde aléatoire.
7. **Configuration Jersey** : un bean `ResourceConfig` enregistre `CompteRestJaxRSAPI`.
8. **Ressource JAX-RS** : `@Path`, `@GET`, `@POST`, `@PUT`, `@DELETE` et `@PathParam`.
9. **JSON + XML** : `@Produces` et `@Consumes({APPLICATION_JSON, APPLICATION_XML})`, avec les dépendances `jakarta.xml.bind-api`, `jaxb-runtime` et `jersey-media-jaxb`.
10. **`@XmlRootElement`** sur `Compte` : JAXB peut ainsi produire `<compte>…</compte>`, et une liste devient `<comptes>…</comptes>`.

```java
@Component
@Path("/banque")
public class CompteRestJaxRSAPI {
    @GET @Path("/comptes")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public List<Compte> getComptes() { return compteRepository.findAll(); }

    @GET @Path("/comptes/{id}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Compte getCompte(@PathParam("id") Long id) {
        return compteRepository.findById(id)
               .orElseThrow(() -> new NotFoundException("Compte " + id + " introuvable")); // 404
    }
    // POST, PUT, DELETE : voir le code
}
```

### Adaptations par rapport à l'énoncé
- **Spring Boot 3 utilise Jakarta EE**, donc les imports sont `jakarta.persistence.*`, `jakarta.ws.rs.*` et `jakarta.xml.bind.annotation.XmlRootElement`, et non plus `javax.*`.
- **Un compte inexistant renvoie 404** grâce à `NotFoundException`. L'énoncé renvoyait `null`, ce qui donnait un 204 sans contenu.
- **Le type est stocké en `EnumType.STRING`** plutôt qu'en `ORDINAL`, ce qui rend la base plus lisible.
- **La date est formatée** avec `@JsonFormat(pattern = "yyyy-MM-dd")` pour le JSON.

## Endpoints
| Méthode | URL | Formats | Réponse |
|---|---|---|---|
| GET | `/banque/comptes` | JSON / XML | 200 + liste |
| GET | `/banque/comptes/{id}` | JSON / XML | 200, ou 404 |
| POST | `/banque/comptes` | JSON / XML | 200 + compte créé |
| PUT | `/banque/comptes/{id}` | JSON / XML | 200, ou 404 |
| DELETE | `/banque/comptes/{id}` | – | 204 |

```bash
curl -H "Accept: application/xml"  http://localhost:8085/banque/comptes
curl -X POST -H "Content-Type: application/json" -d '{"solde":1500,"dateCreation":"2026-12-26","type":"COURANT"}' http://localhost:8085/banque/comptes
```

## Captures d'écran
Démarrage : le `CommandLineRunner` affiche les 3 comptes créés.
![demarrage](screenshots/00-demarrage-logs.jpg)

Tests réels envoyés depuis Chrome. La même ressource renvoie du **JSON** ou du **XML** selon `Accept` :
![get](screenshots/01-get-json-xml.jpg)

`GET /comptes/1` en XML, puis `POST` en JSON et en XML. Les comptes 4 et 5 sont créés :
![post](screenshots/02-get-id-xml-post-json-xml.jpg)

`PUT` du compte 1 (solde passé à 2000), `DELETE` du compte 2 (204), `GET` du compte 2 supprimé (**404**), puis la liste finale :
![put-delete](screenshots/03-put-delete-404-liste.jpg)

Console H2 (`jdbc:h2:mem:banque`) : la table `COMPTE` reflète bien toutes les opérations.
![h2](screenshots/04-h2-console-table-compte.jpg)

## Résumé pour le QCM
- **JAX-RS** est la **spécification** Java (Jakarta EE) des services REST. **Jersey** en est l'**implémentation de référence**. D'autres implémentations existent : RESTEasy, Apache CXF.
- **Annotations clés :**
  - `@Path` : chemin de la ressource ;
  - `@GET`, `@POST`, `@PUT`, `@DELETE` : méthode HTTP ;
  - `@PathParam` : variable dans l'URL ;
  - `@QueryParam` : paramètre `?x=` ;
  - `@Produces` : format de sortie, comparé à l'en-tête `Accept` ;
  - `@Consumes` : format d'entrée, comparé à l'en-tête `Content-Type`.
- **Négociation de contenu** : le client choisit le format avec `Accept: application/json` ou `application/xml`. Le serveur choisit parmi les formats déclarés dans `@Produces`.
- **XML** : il faut **JAXB** (API et implémentation) et `@XmlRootElement` sur la classe. Le **JSON** est géré par **Jackson** (`jersey-media-json-jackson`).
- **Intégration avec Spring Boot** : `spring-boot-starter-jersey`, et un bean `ResourceConfig` qui enregistre les ressources (`register(...)`). La ressource est un `@Component`, donc elle reçoit l'injection Spring (`@Autowired`).
- **Codes HTTP** : 200 OK, 201 Created, 204 No Content (DELETE ou retour `void`), 404 Not Found (`NotFoundException`), 415 Unsupported Media Type (mauvais `Content-Type`), 406 Not Acceptable (`Accept` non supporté).
- **Comparaison avec Spring MVC** (TP8) : Jersey utilise les annotations standard JAX-RS, alors que `@RestController` utilise les annotations propres à Spring.
