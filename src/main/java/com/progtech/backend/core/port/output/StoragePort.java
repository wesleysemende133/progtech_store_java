package com.progtech.backend.core.port.output;

import org.springframework.web.multipart.MultipartFile;

public interface StoragePort {
    String storeProductImage(MultipartFile file);
}
