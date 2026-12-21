package com.ashok.campaignmanagementapi.application.service;

import com.ashok.campaignmanagementapi.application.usecase.ActivateCampaignUseCase;
import com.ashok.campaignmanagementapi.application.usecase.DeactivateCampaignUseCase;
import com.ashok.campaignmanagementapi.application.usecase.ScheduleCampaignUseCase;
import com.ashok.campaignmanagementapi.application.usecase.PublishCampaignUseCase;
import com.ashok.campaignmanagementapi.application.usecase.CancelCampaignUseCase;
import com.ashok.campaignmanagementapi.application.usecase.DeleteCampaignUseCase;
import org.springframework.stereotype.Component;

/**
 * The use cases that move a campaign through its lifecycle, grouped to keep the facade's
 * constructor readable.
 *
 * @param activate activates
 * @param deactivate deactivates
 * @param schedule schedules
 * @param publish publishes
 * @param cancel cancels
 * @param delete deletes
 */
@Component
public record CampaignLifecycle(
        ActivateCampaignUseCase activate,
        DeactivateCampaignUseCase deactivate,
        ScheduleCampaignUseCase schedule,
        PublishCampaignUseCase publish,
        CancelCampaignUseCase cancel,
        DeleteCampaignUseCase delete) {
}
