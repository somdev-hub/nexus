package com.nexus.iam.gateway.service.implementations;

import com.nexus.iam.gateway.service.interfaces.HrOrgService;
import com.nexus.iam.properties.HrWebConstants;
import com.nexus.iam.utils.CommonUtils;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * HR Organization Service Implementation
 *
 * <p>Proxies organization bank/account details and organization addresses to the HR module ({@code
 * /hr/orgs/...}). The caller's Authorization token is forwarded so HR can validate it.
 */
@Service
@RequiredArgsConstructor
public class HrOrgServiceImpl implements HrOrgService {

    private final RestService restService;
    private final WebConstants webConstants;
    private final HrWebConstants hr;
    private final CommonUtils commonUtils;

    private Map<String, String> headers(String authToken) {
        return commonUtils.buildJsonHeaders(authToken);
    }

    @Override
    public ResponseEntity<?> createOrgAccountInfo(Long orgId, String dto, String authToken) {
        String url = CommonUtils.buildUrl(hr.getHrOrgsByIdAccountInfo(), orgId);
        return restService.iamRestCall(url, dto, headers(authToken), HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getOrgAccountInfo(Long orgId, String authToken) {
        String url = CommonUtils.buildUrl(hr.getHrOrgsByIdAccountInfo(), orgId);
        return restService.iamRestCall(url, null, headers(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateOrgAccountInfo(Long orgId, String dto, String authToken) {
        String url = CommonUtils.buildUrl(hr.getHrOrgsByIdAccountInfo(), orgId);
        return restService.iamRestCall(url, dto, headers(authToken), HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> deleteOrgAccountInfo(Long orgId, String authToken) {
        String url = CommonUtils.buildUrl(hr.getHrOrgsByIdAccountInfo(), orgId);
        return restService.iamRestCall(url, null, headers(authToken), HttpMethod.DELETE, null);
    }

    @Override
    public ResponseEntity<?> createOrgAddress(Long orgId, String dto, String authToken) {
        String url = CommonUtils.buildUrl(hr.getHrOrgsByIdAddresses(), orgId);
        return restService.iamRestCall(url, dto, headers(authToken), HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getOrgAddresses(Long orgId, String authToken) {
        String url = CommonUtils.buildUrl(hr.getHrOrgsByIdAddresses(), orgId);
        return restService.iamRestCall(url, null, headers(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getOrgAddress(Long orgId, Long addressId, String authToken) {
        String url = CommonUtils.buildUrl(hr.getHrOrgsByIdAddressesByAddressId(), orgId, addressId);
        return restService.iamRestCall(url, null, headers(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateOrgAddress(
            Long orgId, Long addressId, String dto, String authToken) {
        String url = CommonUtils.buildUrl(hr.getHrOrgsByIdAddressesByAddressId(), orgId, addressId);
        return restService.iamRestCall(url, dto, headers(authToken), HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> deleteOrgAddress(Long orgId, Long addressId, String authToken) {
        String url = CommonUtils.buildUrl(hr.getHrOrgsByIdAddressesByAddressId(), orgId, addressId);
        return restService.iamRestCall(url, null, headers(authToken), HttpMethod.DELETE, null);
    }
}
