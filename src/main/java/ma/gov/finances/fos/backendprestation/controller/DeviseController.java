package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.dto.DeviseDTO;
import ma.gov.finances.fos.backendprestation.repository.DeviseRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/devises")
public class DeviseController {

    private final DeviseRepository deviseRepository;

    public DeviseController(DeviseRepository deviseRepository) {
        this.deviseRepository = deviseRepository;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public List<DeviseDTO> getAllDevises() {
        return deviseRepository.findByActifTrueOrderByCodeAsc()
                .stream()
                .map(DeviseDTO::new)
                .collect(Collectors.toList());
    }
}
