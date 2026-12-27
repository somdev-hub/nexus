package com.nexus.core.service.interfaces;

import com.nexus.core.payload.MaterialDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface MaterialService {
    public ResponseEntity<?> addMaterial(MaterialDto materialDto);

    public ResponseEntity<?> getMaterialByIdAndOrg(Long id, Long orgId);

    public ResponseEntity<?> getAllMaterialsByOrgId(Long orgId, Pageable pageable);
}
