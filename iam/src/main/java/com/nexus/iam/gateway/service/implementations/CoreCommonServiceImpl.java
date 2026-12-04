package com.nexus.iam.gateway.service.implementations;

import com.nexus.iam.gateway.service.interfaces.CoreCommonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Core Common Service Implementation
 *
 * <p>Handles common Core module operations through IAM gateway that are not specific to retailer,
 * supplier, or logistics. All HTTP calls to Core module are handled here using RestService.
 */
@Service
@RequiredArgsConstructor
public class CoreCommonServiceImpl implements CoreCommonService {
}
