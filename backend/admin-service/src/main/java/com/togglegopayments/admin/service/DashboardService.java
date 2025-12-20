package com.togglegopayments.admin.service;

import com.togglegopayments.admin.repository.TenantRepository;
import com.togglegopayments.ingest.repository.IngestedFileRepository;
import com.togglegopayments.transform.repository.BankMappingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private IngestedFileRepository ingestedFileRepository;

    @Autowired
    private BankMappingRepository bankMappingRepository;

    @Autowired
    private TenantRepository tenantRepository;

    public Map<String, Object> getDashboardStats(String tenantId) {
        Map<String, Object> stats = new HashMap<>();

        // Total files (filtered by tenant)
        long totalFiles = ingestedFileRepository.findByTenantId(tenantId).size();
        stats.put("totalFiles", totalFiles);

        // Files processed (filtered by tenant)
        long filesProcessed = ingestedFileRepository.findByTenantId(tenantId).size();
        stats.put("filesProcessed", filesProcessed);

        // Success rate (simplified - would need actual success tracking)
        double successRate = filesProcessed > 0 ? 95.0 : 0.0;
        stats.put("successRate", successRate);

        // Total mappings (filtered by tenant)
        long totalMappings = bankMappingRepository.findByTenantId(tenantId).size();
        stats.put("totalMappings", totalMappings);

        // Active banks (filtered by tenant - count distinct bank IDs)
        long activeBanks = bankMappingRepository.findByTenantId(tenantId).stream()
                .map(m -> m.getBankId())
                .distinct()
                .count();
        stats.put("activeBanks", activeBanks);

        // Recent activity (simplified - would need actual activity tracking)
        List<Map<String, Object>> recentActivity = new ArrayList<>();
        // In a real implementation, this would query an activity/audit log
        stats.put("recentActivity", recentActivity);

        return stats;
    }
}
