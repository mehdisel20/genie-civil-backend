package com.example.genie.civil.service;

import com.example.genie.civil.dto.PointageDTO;
import com.example.genie.civil.dto.PointageSummaryDTO;
import com.example.genie.civil.entity.Client;
import com.example.genie.civil.entity.Pointage;
import com.example.genie.civil.entity.Utilisateur;
import com.example.genie.civil.mapper.PointageMapper;
import com.example.genie.civil.repository.ClientRepository;
import com.example.genie.civil.repository.PointageRepository;
import com.example.genie.civil.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class PointageService {

    private final PointageRepository pointageRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final PointageMapper pointageMapper;

    public PointageService(PointageRepository pointageRepository,
                           UtilisateurRepository utilisateurRepository,
                           ClientRepository clientRepository,
                           PointageMapper pointageMapper) {
        this.pointageRepository = pointageRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.clientRepository = clientRepository;
        this.pointageMapper = pointageMapper;
    }

    public PointageDTO create(PointageDTO dto) {
        validateChronology(dto.getDateHeureDebut(), dto.getDateHeureFin());

        Pointage pointage = pointageMapper.toEntity(dto);

        Utilisateur utilisateur = utilisateurRepository.findById(dto.getIdUtilisateur())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        if (hasOverlap(dto.getIdUtilisateur(), dto.getDateHeureDebut(), dto.getDateHeureFin())) {
            throw new RuntimeException("Chevauchement detecte: cet utilisateur a deja un pointage sur cette periode");
        }

        pointage.setUtilisateur(utilisateur);

        if (dto.getIdClient() != null) {
            Client client = clientRepository.findById(dto.getIdClient())
                    .orElseThrow(() -> new RuntimeException("Client introuvable"));
            pointage.setClient(client);
        }

        long minutes = Duration.between(dto.getDateHeureDebut(), dto.getDateHeureFin()).toMinutes();
        pointage.setDureeMinutes((int) minutes);
        pointage.setValideAdmin(false);

        Pointage saved = pointageRepository.save(pointage);
        return pointageMapper.toDTO(saved);
    }

    public List<PointageDTO> findAll() {
        return pointageMapper.toDTOList(pointageRepository.findAll());
    }

    public PointageSummaryDTO getSummaryForUser(Long userId, LocalDate referenceDate) {
        utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        int totalJournalier = totalMinutesByPeriod(userId,
                referenceDate.atStartOfDay(),
                referenceDate.atTime(LocalTime.MAX));

        LocalDate startWeek = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endWeek = referenceDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        int totalHebdomadaire = totalMinutesByPeriod(userId,
                startWeek.atStartOfDay(),
                endWeek.atTime(LocalTime.MAX));

        LocalDate startMonth = referenceDate.withDayOfMonth(1);
        LocalDate endMonth = referenceDate.with(TemporalAdjusters.lastDayOfMonth());
        int totalMensuel = totalMinutesByPeriod(userId,
                startMonth.atStartOfDay(),
                endMonth.atTime(LocalTime.MAX));

        return PointageSummaryDTO.builder()
                .idUtilisateur(userId)
                .totalJournalierMinutes(totalJournalier)
                .totalHebdomadaireMinutes(totalHebdomadaire)
                .totalMensuelMinutes(totalMensuel)
                .build();
    }

    public PointageSummaryDTO getGlobalSummary(LocalDate referenceDate) {
        int totalJournalier = totalMinutesAllByPeriod(
                referenceDate.atStartOfDay(),
                referenceDate.atTime(LocalTime.MAX)
        );

        LocalDate startWeek = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endWeek = referenceDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        int totalHebdomadaire = totalMinutesAllByPeriod(
                startWeek.atStartOfDay(),
                endWeek.atTime(LocalTime.MAX)
        );

        LocalDate startMonth = referenceDate.withDayOfMonth(1);
        LocalDate endMonth = referenceDate.with(TemporalAdjusters.lastDayOfMonth());
        int totalMensuel = totalMinutesAllByPeriod(
                startMonth.atStartOfDay(),
                endMonth.atTime(LocalTime.MAX)
        );

        return PointageSummaryDTO.builder()
                .idUtilisateur(null)
                .totalJournalierMinutes(totalJournalier)
                .totalHebdomadaireMinutes(totalHebdomadaire)
                .totalMensuelMinutes(totalMensuel)
                .build();
    }

    private void validateChronology(LocalDateTime debut, LocalDateTime fin) {
        if (debut == null || fin == null) {
            throw new RuntimeException("Date de debut et date de fin sont obligatoires");
        }
        if (!fin.isAfter(debut)) {
            throw new RuntimeException("Date Fin doit etre strictement superieure a Date Debut");
        }
    }

    private boolean hasOverlap(Long userId, LocalDateTime debut, LocalDateTime fin) {
        return pointageRepository
                .existsByUtilisateur_IdUtilisateurAndDateHeureDebutLessThanAndDateHeureFinGreaterThan(userId, fin, debut);
    }

    private int totalMinutesByPeriod(Long userId, LocalDateTime start, LocalDateTime end) {
        return pointageRepository.findByUtilisateur_IdUtilisateurAndDateHeureDebutBetween(userId, start, end)
                .stream()
                .map(Pointage::getDureeMinutes)
                .filter(minutes -> minutes != null && minutes > 0)
                .mapToInt(Integer::intValue)
                .sum();
    }

    private int totalMinutesAllByPeriod(LocalDateTime start, LocalDateTime end) {
        return pointageRepository.findByDateHeureDebutBetween(start, end)
                .stream()
                .map(Pointage::getDureeMinutes)
                .filter(minutes -> minutes != null && minutes > 0)
                .mapToInt(Integer::intValue)
                .sum();
    }
}
