package com.econstruction.service;

import com.econstruction.entity.BuildingPermitApplication;

import java.io.File;

public interface EmailService {

    void sendSimpleEmail(String to, String subject, String body);

    void sendReportToCitizen(String to, String subject, String body, File attachment);

    void sendApprovedApplicationEmail(BuildingPermitApplication application, File attachment);

    void sendRejectedApplicationEmail(BuildingPermitApplication application, String rejectionReason);
}
