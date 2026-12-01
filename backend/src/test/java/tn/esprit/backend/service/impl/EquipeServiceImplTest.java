package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires de EquipeServiceImpl.
 * Les repositories sont simulés avec Mockito : aucune base de données n'est nécessaire.
 */
@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    private EquipeRepository equipeRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private EquipeServiceImpl equipeService;

    private Equipe equipe;
    private Entreprise entreprise;
    private Projet projet;

    @BeforeEach
    void setUp() {
        equipe = Equipe.builder()
                .id(1L)
                .nom("Equipe Alpha")
                .specialite("DevOps")
                .projets(new ArrayList<>())
                .build();

        entreprise = new Entreprise();
        entreprise.setId(10L);
        entreprise.setNom("Esprit");

        projet = new Projet();
        projet.setId(100L);
        projet.setSujet("Pipeline CI/CD");
    }

    @Test
    @DisplayName("addEquipe : enregistre l'équipe et retourne l'équipe sauvegardée")
    void addEquipe_doitEnregistrerEquipe() {
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe resultat = equipeService.addEquipe(equipe);

        assertNotNull(resultat);
        assertEquals("Equipe Alpha", resultat.getNom());
        verify(equipeRepository, times(1)).save(equipe);
    }

    @Test
    @DisplayName("updateEquipe : enregistre les modifications de l'équipe")
    void updateEquipe_doitMettreAJourEquipe() {
        equipe.setSpecialite("Cloud");
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe resultat = equipeService.updateEquipe(equipe);

        assertEquals("Cloud", resultat.getSpecialite());
        verify(equipeRepository).save(equipe);
    }

    @Test
    @DisplayName("getEquipeById : retourne l'équipe quand elle existe")
    void getEquipeById_existante() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));

        Equipe resultat = equipeService.getEquipeById(1L);

        assertNotNull(resultat);
        assertEquals(1L, resultat.getId());
        verify(equipeRepository).findById(1L);
    }

    @Test
    @DisplayName("getEquipeById : retourne null quand l'équipe n'existe pas")
    void getEquipeById_inexistante() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(equipeService.getEquipeById(99L));
    }

    @Test
    @DisplayName("getAllEquipes : retourne toutes les équipes")
    void getAllEquipes_doitRetournerListe() {
        Equipe equipe2 = Equipe.builder().id(2L).nom("Equipe Beta").build();
        when(equipeRepository.findAll()).thenReturn(List.of(equipe, equipe2));

        List<Equipe> resultat = equipeService.getAllEquipes();

        assertEquals(2, resultat.size());
        verify(equipeRepository).findAll();
    }

    @Test
    @DisplayName("getEquipesByEntreprise : retourne les équipes d'une entreprise")
    void getEquipesByEntreprise_doitFiltrerParEntreprise() {
        when(equipeRepository.findByEntrepriseId(10L)).thenReturn(List.of(equipe));

        List<Equipe> resultat = equipeService.getEquipesByEntreprise(10L);

        assertEquals(1, resultat.size());
        assertEquals("Equipe Alpha", resultat.get(0).getNom());
        verify(equipeRepository).findByEntrepriseId(10L);
    }

    @Test
    @DisplayName("deleteEquipe : supprime l'équipe par son identifiant")
    void deleteEquipe_doitSupprimer() {
        equipeService.deleteEquipe(1L);

        verify(equipeRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("assignEquipeToEntreprise : affecte l'entreprise à l'équipe")
    void assignEquipeToEntreprise_doitAffecterEntreprise() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(10L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe resultat = equipeService.assignEquipeToEntreprise(1L, 10L);

        assertNotNull(resultat.getEntreprise());
        assertEquals("Esprit", resultat.getEntreprise().getNom());
        verify(equipeRepository).save(equipe);
    }

    @Test
    @DisplayName("assignEquipeToProjet : ajoute le projet à la liste des projets de l'équipe")
    void assignEquipeToProjet_doitAjouterProjet() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(100L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe resultat = equipeService.assignEquipeToProjet(1L, 100L);

        assertEquals(1, resultat.getProjets().size());
        assertEquals("Pipeline CI/CD", resultat.getProjets().get(0).getSujet());
        verify(equipeRepository).save(equipe);
    }
}
