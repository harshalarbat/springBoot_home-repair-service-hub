package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class RepairRequestService {

    private final RepairRequestRepository requestRepository;
    private final CustomerProfileRepository profileRepository;

    public RepairRequestService(RepairRequestRepository requestRepository,
                                CustomerProfileRepository profileRepository) {
        this.requestRepository = requestRepository;
        this.profileRepository = profileRepository;
    }

    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        RepairRequest entity = new RepairRequest();
        entity.setTitle(request.getTitle().trim());
        entity.setDescription(request.getDescription().trim());
        entity.setTags(request.getTags());
        entity.setOwner(getOwner(request.getOwnerId()));
        return toResponse(requestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findAll() {
        return requestRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        return toResponse(getRequest(id));
    }

    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest entity = getRequest(id);
        entity.setTitle(request.getTitle().trim());
        entity.setDescription(request.getDescription().trim());
        entity.setTags(request.getTags());
        entity.setOwner(getOwner(request.getOwnerId()));
        return toResponse(requestRepository.save(entity));
    }

    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest entity = getRequest(id);
        if (request.getTitle() != null) {
            requireText(request.getTitle(), "title");
            entity.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            requireText(request.getDescription(), "description");
            entity.setDescription(request.getDescription().trim());
        }
        if (request.getTags() != null) {
            if (request.getTags().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tags cannot be empty");
            }
            entity.setTags(request.getTags());
        }
        if (request.getOwnerId() != null) {
            entity.setOwner(getOwner(request.getOwnerId()));
        }
        return toResponse(requestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag is required");
        }
        return requestRepository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile not found");
        }
        return requestRepository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private RepairRequest getRequest(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Repair request not found"));
    }

    private CustomerProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile not found"));
    }

    private void requireText(String value, String field) {
        if (value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " cannot be blank");
        }
    }

    private RepairRequestResponse toResponse(RepairRequest request) {
        return new RepairRequestResponse(request.getId(), request.getTitle(), request.getDescription(),
                request.getTags(), request.getOwner().getId());
    }
}
