package ma.rest.spring.api;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import ma.rest.spring.entities.Compte;
import ma.rest.spring.repositories.CompteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Path("/banque")
public class CompteRestJaxRSAPI {

    @Autowired
    private CompteRepository compteRepository;

    // READ : tous les comptes (JSON ou XML selon l'en-tete Accept)
    @GET
    @Path("/comptes")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public List<Compte> getComptes() {
        return compteRepository.findAll();
    }

    // READ : un compte par son id
    @GET
    @Path("/comptes/{id}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Compte getCompte(@PathParam("id") Long id) {
        return compteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Compte " + id + " introuvable")); // HTTP 404
    }

    // CREATE
    @POST
    @Path("/comptes")
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Compte addCompte(Compte compte) {
        return compteRepository.save(compte);
    }

    // UPDATE
    @PUT
    @Path("/comptes/{id}")
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Compte updateCompte(@PathParam("id") Long id, Compte compte) {
        Compte existing = compteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Compte " + id + " introuvable"));
        existing.setSolde(compte.getSolde());
        existing.setDateCreation(compte.getDateCreation());
        existing.setType(compte.getType());
        return compteRepository.save(existing);
    }

    // DELETE (reponse 204 No Content)
    @DELETE
    @Path("/comptes/{id}")
    public void deleteCompte(@PathParam("id") Long id) {
        compteRepository.deleteById(id);
    }
}
