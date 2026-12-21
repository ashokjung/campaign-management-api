package com.ashok.campaignmanagementapi.application.service;

import java.util.UUID;

import com.ashok.campaignmanagementapi.application.dto.*;
import com.ashok.campaignmanagementapi.application.port.CampaignQueryPort;
import com.ashok.campaignmanagementapi.domain.campaign.exception.CampaignNotFoundException;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/** Read side of the application. */
@Service
public class CampaignQueryService {

    private static final int HISTORY_SIZE = 20;

    private final CampaignQueryPort queries;

    public CampaignQueryService(CampaignQueryPort queries) {
        this.queries = queries;
    }

    @Transactional(readOnly = true)
    public PageResult<CampaignSummary> search(CampaignSearchCriteria criteria, PageQuery page) {
        return queries.search(criteria, page);
    }

    /**
     * Reads one campaign. The details come from several queries, and REPEATABLE_READ makes all of
     * them see the same moment, so the status always matches the latest history entry.
     *
     * @param id campaign
     * @return its details
     */
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public CampaignDetails get(UUID id) {
        CampaignId campaignId = new CampaignId(id);
        return queries.findDetails(campaignId, HISTORY_SIZE)
                .orElseThrow(() -> new CampaignNotFoundException(campaignId));
    }
}
