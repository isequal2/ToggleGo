package com.togglegopayments.transform.service;

import com.togglegopayments.common.event.EventPublisher;
import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.transform.model.BankMapping;
import com.togglegopayments.transform.repository.BankMappingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransformServiceTest {
    
    @Mock
    private BankMappingRepository mappingRepository;
    
    @Mock
    private EventPublisher eventPublisher;
    
    @InjectMocks
    private TransformService transformService;
    
    @BeforeEach
    void setUp() {
        TenantContext.setTenantId("test-tenant");
    }
    
    @Test
    void testTransform_NoMappingFound() {
        // Given
        when(mappingRepository.findFirstByTenantIdAndBankIdAndIsActiveTrueOrderByVersionDesc(anyString(), anyString()))
                .thenReturn(Optional.empty());
        
        // When
        TransformService.TransformResult result = transformService.transform(
                "file-123", "path/to/file", "bank-a", null);
        
        // Then
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("No active mapping"));
    }
    
    @Test
    void testTransform_Success() {
        // Given
        BankMapping mapping = new BankMapping();
        mapping.setBankId("bank-a");
        mapping.setVersion(1);
        mapping.setMappingDefinition("{\"fieldMappings\": []}");
        
        when(mappingRepository.findFirstByTenantIdAndBankIdAndIsActiveTrueOrderByVersionDesc(anyString(), anyString()))
                .thenReturn(Optional.of(mapping));
        
        // When
        TransformService.TransformResult result = transformService.transform(
                "file-123", "path/to/file", "bank-a", null);
        
        // Then
        assertTrue(result.isSuccess());
        assertNotNull(result.getTransformedPath());
        verify(eventPublisher, times(1)).publish(any(), anyString(), any());
    }
}

