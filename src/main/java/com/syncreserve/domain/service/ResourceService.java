package com.syncreserve.domain.service;

import com.syncreserve.application.dto.ResourceRequest;
import com.syncreserve.application.dto.ResourceResponse;
import com.syncreserve.application.mapper.ResourceMapper;
import com.syncreserve.domain.model.Resource;
import com.syncreserve.domain.model.ResourceCategory;
import com.syncreserve.domain.repository.ResourceRepository;
import com.syncreserve.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private static final Logger log = LoggerFactory.getLogger(ResourceService.class);

    private final ResourceRepository resourceRepository;
    private final ResourceMapper resourceMapper;

    public Page<ResourceResponse> findAll(Pageable pageable) {
        log.debug("Finding all active resources with pagination: {}", pageable);
        return resourceRepository.findByActiveTrue(pageable)
                .map(resourceMapper::toResponse);
    }

    @Cacheable(value = "resources", key = "#id")
    public ResourceResponse findById(Long id) {
        log.debug("Finding resource by id: {}", id);
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource", id));
        return resourceMapper.toResponse(resource);
    }

    public List<ResourceResponse> findByCategory(ResourceCategory category) {
        log.debug("Finding resources by category: {}", category);
        return resourceRepository.findByCategoryAndActiveTrue(category)
                .stream()
                .map(resourceMapper::toResponse)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "resources", allEntries = true)
    public ResourceResponse create(ResourceRequest request) {
        log.info("Creating resource: {}", request.name());
        Resource resource = resourceMapper.toEntity(request);
        resource.setActive(true);
        resource = resourceRepository.save(resource);
        log.info("Resource created with id: {}", resource.getId());
        return resourceMapper.toResponse(resource);
    }

    @Transactional
    @CacheEvict(value = "resources", key = "#id")
    public ResourceResponse update(Long id, ResourceRequest request) {
        log.info("Updating resource with id: {}", id);
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource", id));

        resource.setName(request.name());
        resource.setDescription(request.description());
        resource.setCategory(request.category());
        resource.setLocation(request.location());
        resource.setCapacity(request.capacity());

        resource = resourceRepository.save(resource);
        log.info("Resource updated: {}", resource.getId());
        return resourceMapper.toResponse(resource);
    }

    @Transactional
    @CacheEvict(value = "resources", key = "#id")
    public void delete(Long id) {
        log.info("Soft deleting resource with id: {}", id);
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource", id));
        resource.setActive(false);
        resourceRepository.save(resource);
        log.info("Resource soft deleted: {}", id);
    }
}