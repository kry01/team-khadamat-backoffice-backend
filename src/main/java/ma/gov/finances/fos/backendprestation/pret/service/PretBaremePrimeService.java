package ma.gov.finances.fos.backendprestation.pret.service;

import ma.gov.finances.fos.backendprestation.pret.exception.PretApiException;
import ma.gov.finances.fos.backendprestation.pret.model.PretBaremePrime;
import ma.gov.finances.fos.backendprestation.pret.repository.PretBaremePrimeRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Service
public class PretBaremePrimeService {

    public static final List<String> DEFAULT_ECHELLES = List.of("06", "07", "08", "09", "10", "11", "12", "13");
    public static final List<String> DEFAULT_ECHELONS = List.of("01", "02", "03", "04", "05", "06", "07", "08", "09", "10");

    public record BaremePrimeItemDto(
            Long id,
            String echelle,
            String echelon,
            BigDecimal montantPrime,
            boolean actif,
            LocalDateTime updatedAtUtc
    ) {}

    public record SaveBaremePrimeEntry(
            String echelle,
            String echelon,
            BigDecimal montantPrime,
            Boolean actif
    ) {}

    public record BulkSaveBaremePrimeRequest(
            List<SaveBaremePrimeEntry> entries
    ) {}

    private final PretBaremePrimeRepository repository;

    public PretBaremePrimeService(PretBaremePrimeRepository repository) {
        this.repository = repository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedDefaultGridIfEmpty() {
        if (repository.count() > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        List<PretBaremePrime> toSave = new ArrayList<>();
        // Base amounts per échelle (placeholder values editable by FOS admin in Back-Office Paramètres)
        int[] baseByEchelle = {2500, 3000, 3500, 4200, 5000, 6200, 7800, 9500};
        for (int i = 0; i < DEFAULT_ECHELLES.size(); i++) {
            String ech = DEFAULT_ECHELLES.get(i);
            int base = baseByEchelle[i];
            for (int j = 0; j < DEFAULT_ECHELONS.size(); j++) {
                String echelon = DEFAULT_ECHELONS.get(j);
                PretBaremePrime row = new PretBaremePrime();
                row.setEchelle(ech);
                row.setEchelon(echelon);
                row.setMontantPrime(BigDecimal.valueOf(base + (j * 150L)).setScale(2, RoundingMode.HALF_UP));
                row.setActif(true);
                row.setUpdatedAtUtc(now);
                toSave.add(row);
            }
        }
        repository.saveAll(toSave);
    }

    @Transactional(readOnly = true)
    public List<BaremePrimeItemDto> listAll() {
        return repository.findAllByOrderByEchelleAscEchelonAsc().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public List<BaremePrimeItemDto> bulkSave(BulkSaveBaremePrimeRequest request) {
        if (request == null || request.entries() == null || request.entries().isEmpty()) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "EMPTY_BAREME", "Aucune entrée fournie pour le barème des primes.");
        }
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        for (SaveBaremePrimeEntry entry : request.entries()) {
            String echelle = normalizeTwoDigit(entry.echelle(), "Échelle");
            String echelon = normalizeTwoDigit(entry.echelon(), "Échelon");
            BigDecimal montant = entry.montantPrime() != null ? entry.montantPrime() : BigDecimal.ZERO;
            if (montant.signum() < 0) {
                throw new PretApiException(HttpStatus.BAD_REQUEST, "NEGATIVE_PRIME",
                        "Le montant de la prime ne peut pas être négatif (" + echelle + " / " + echelon + ").");
            }

            PretBaremePrime entity = repository.findByEchelleAndEchelon(echelle, echelon)
                    .orElseGet(() -> {
                        PretBaremePrime fresh = new PretBaremePrime();
                        fresh.setEchelle(echelle);
                        fresh.setEchelon(echelon);
                        return fresh;
                    });
            entity.setMontantPrime(montant.setScale(2, RoundingMode.HALF_UP));
            entity.setActif(entry.actif() == null || entry.actif());
            entity.setUpdatedAtUtc(now);
            repository.save(entity);
        }
        repository.flush();
        return listAll();
    }

    private BaremePrimeItemDto toDto(PretBaremePrime e) {
        return new BaremePrimeItemDto(
                e.getId(),
                e.getEchelle(),
                e.getEchelon(),
                e.getMontantPrime(),
                e.isActif(),
                e.getUpdatedAtUtc()
        );
    }

    private static String normalizeTwoDigit(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_BAREME_KEY", fieldLabel + " obligatoire.");
        }
        String clean = raw.trim().toUpperCase();
        if ("HE".equals(clean) || "HC".equals(clean)) {
            return "12";
        }
        if (clean.matches("\\d")) {
            return "0" + clean;
        }
        return clean;
    }
}
