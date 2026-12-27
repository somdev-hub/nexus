package com.nexus.iam.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Data
@Component
@PropertySource("classpath:application-urls.properties")
public class DmsWebConstants {

    @Value("${dms.upload.url}")
    private String dmsUpload;

    @Value("${dms.upload.common.url}")
    private String dmsUploadCommon;

    @Value("${dms.upload.org.url}")
    private String dmsUploadOrg;
}
