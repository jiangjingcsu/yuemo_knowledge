package com.yuemo.knowledge.listener;

import com.yuemo.knowledge.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MinioInitListener {

    private final FileUploadService fileUploadService;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        try {
            fileUploadService.ensureBucketExists();
            log.info("MinIO 初始化完成");
        } catch (Exception e) {
            log.error("MinIO 初始化失败", e);
        }
    }
}
