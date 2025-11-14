package com.togglegopayments.ingest.service;

import com.togglegopayments.common.event.EventPublisher;
import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.ingest.model.IngestedFile;
import com.togglegopayments.ingest.repository.IngestedFileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IngestServiceTest {
    
    @Mock
    private IngestedFileRepository repository;
    
    @Mock
    private StorageService storageService;
    
    @Mock
    private EventPublisher eventPublisher;
    
    @InjectMocks
    private IngestService ingestService;
    
    @BeforeEach
    void setUp() {
        TenantContext.setTenantId("test-tenant");
    }
    
    @Test
    void testIngestFile_Success() {
        // Given
        String fileName = "test.xml";
        InputStream inputStream = new ByteArrayInputStream("<xml>test</xml>".getBytes());
        String contentType = "application/xml";
        long size = 20;
        
        when(repository.findByTenantIdAndFileHash(anyString(), anyString())).thenReturn(Optional.empty());
        when(storageService.storeFile(anyString(), anyString(), any(), anyString(), anyLong()))
                .thenReturn("test/path/file.xml");
        when(repository.save(any(IngestedFile.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        IngestedFile result = ingestService.ingestFile(fileName, inputStream, contentType, size);
        
        // Then
        assertNotNull(result);
        assertEquals(fileName, result.getFileName());
        assertEquals(IngestedFile.IngestStatus.COMPLETED, result.getStatus());
        verify(repository, times(1)).save(any(IngestedFile.class));
        verify(eventPublisher, times(1)).publish(any(), anyString(), any());
    }
    
    @Test
    void testIngestFile_Duplicate() {
        // Given
        String fileName = "test.xml";
        InputStream inputStream = new ByteArrayInputStream("<xml>test</xml>".getBytes());
        IngestedFile existing = new IngestedFile();
        
        when(repository.findByTenantIdAndFileHash(anyString(), anyString()))
                .thenReturn(Optional.of(existing));
        
        // When/Then
        assertThrows(IllegalArgumentException.class, () -> {
            ingestService.ingestFile(fileName, inputStream, "application/xml", 20);
        });
        
        verify(repository, never()).save(any());
    }
}

