package com.example.getion_foyer.services;

import com.example.getion_foyer.entities.Chambre;
import com.example.getion_foyer.entities.TypeChambre;
import com.example.getion_foyer.repositories.ChambreRepository;
import com.example.getion_foyer.repositories.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChambreService implements IChambreService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ChambreService.class);

    private final ChambreRepository repository;
    private final ReservationRepository reservationRepository;

    public ChambreService(ChambreRepository repository, ReservationRepository reservationRepository) {
        this.repository = repository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public List<Chambre> retrieveAllChambres() {
        return repository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long chambreId) {
        return repository.findById(chambreId).orElse(null);
    }

    @Override
    public Chambre addChambre(Chambre chambre) {
        if (repository.existsByNumeroChambre(chambre.getNumeroChambre())) {
            throw new IllegalStateException(
                    "Une chambre existe déjà avec le numéro " + chambre.getNumeroChambre());
        }
        return repository.save(chambre);
    }

    @Override
    public void removeChambre(Long chambreId) {
        repository.deleteById(chambreId);
    }

    @Override
    public Chambre modifyChambre(Chambre chambre) {
        if (repository.existsByNumeroChambreAndIdChambreNot(
                chambre.getNumeroChambre(), chambre.getIdChambre())) {
            throw new IllegalStateException(
                    "Une chambre existe déjà avec le numéro " + chambre.getNumeroChambre());
        }
        return repository.save(chambre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresParNomUniversite(String nomUniversite) {
        return repository.findByBloc_Foyer_Universite_NomUniversite(nomUniversite);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC) {
        return repository.findChambresByBlocAndType(idBloc, typeC);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresParBlocEtTypeKeywords(long idBloc, TypeChambre typeC) {
        return repository.findByBloc_IdBlocAndTypeC(idBloc, typeC);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite, TypeChambre type) {
        return repository.findByBloc_Foyer_Universite_NomUniversiteAndTypeC(nomUniversite, type)
                .stream()
                .filter(chambre -> !aUneReservationValideCetteAnnee(chambre))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> afficherChambresNonReserveesAnneeUniversitaireActuelle() {
        return repository.findAll().stream()
                .filter(chambre -> chambre.getBloc() != null
                        && chambre.getBloc().getFoyer() != null
                        && chambre.getBloc().getFoyer().getUniversite() != null)
                .filter(chambre -> !aUneReservationValideCetteAnnee(chambre))
                .toList();
    }

    @Scheduled(
            cron = "${foyer.scheduler.cron:0 0 0 * * *}",
            zone = "${foyer.scheduler.zone:Europe/Paris}")
    public void afficherChambresNonReserveesPourToutesLesUniversites() {
        List<Long> numeros = afficherChambresNonReserveesAnneeUniversitaireActuelle()
                .stream()
                .map(Chambre::getNumeroChambre)
                .toList();
        LOGGER.info("Chambres non réservées pour l'année universitaire actuelle : {}", numeros);
    }

    private boolean aUneReservationValideCetteAnnee(Chambre chambre) {
        return !reservationRepository
                .findByChambre_IdChambreAndAnneeUniversitaireBetweenAndEstValideTrue(
                        chambre.getIdChambre(),
                        AnneeUniversitaireUtils.debutAnneeUniversitaireActuelle(),
                        AnneeUniversitaireUtils.finAnneeUniversitaireActuelle())
                .isEmpty();
    }
}
