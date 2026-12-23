package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CustomerProfileService {

    private final CustomerProfileRepository repository;

    public CustomerProfileService(CustomerProfileRepository repository) {
        this.repository = repository;
    }

    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        ensureEmailAvailable(request.getEmail(), null);
        CustomerProfile profile = new CustomerProfile();
        profile.setName(request.getName().trim());
        profile.setEmail(request.getEmail().trim());
        profile.setDescription(request.getDescription().trim());
        profile.setTags(request.getTags());
        return toResponse(saveSafely(profile));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile profile = getProfile(id);
        ensureEmailAvailable(request.getEmail(), id);
        profile.setName(request.getName().trim());
        profile.setEmail(request.getEmail().trim());
        profile.setDescription(request.getDescription().trim());
        profile.setTags(request.getTags());
        return toResponse(saveSafely(profile));
    }

    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile profile = getProfile(id);
        if (request.getName() != null) {
            requireText(request.getName(), "name");
            profile.setName(request.getName().trim());
        }
        if (request.getEmail() != null) {
            requireText(request.getEmail(), "email");
            ensureEmailAvailable(request.getEmail(), id);
            profile.setEmail(request.getEmail().trim());
        }
        if (request.getDescription() != null) {
            requireText(request.getDescription(), "description");
            profile.setDescription(request.getDescription().trim());
        }
        if (request.getTags() != null) {
            if (request.getTags().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tags cannot be empty");
            }
            profile.setTags(request.getTags());
        }
        return toResponse(saveSafely(profile));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag is required");
        }
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    private CustomerProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile not found"));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
            }
        });
    }

    private CustomerProfile saveSafely(CustomerProfile profile) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
        }
    }

    private void requireText(String value, String field) {
        if (value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " cannot be blank");
        }
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getDescription(), profile.getTags());
    }
}
