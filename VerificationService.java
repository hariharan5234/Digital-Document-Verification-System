package com.wipro.ddvs.service;

import java.util.ArrayList;

import com.wipro.ddvs.entity.Document;
import com.wipro.ddvs.entity.Officer;
import com.wipro.ddvs.entity.User;
import com.wipro.ddvs.entity.VerificationLog;
import com.wipro.ddvs.util.DocumentNotFoundException;
import com.wipro.ddvs.util.InvalidVerificationException;
import com.wipro.ddvs.util.OfficerNotFoundException;
import com.wipro.ddvs.util.UserNotFoundException;

public class VerificationService {

    private ArrayList<User> users;
    private ArrayList<Document> documents;
    private ArrayList<Officer> officers;
    private ArrayList<VerificationLog> logs;

    public VerificationService(ArrayList<User> users,
            ArrayList<Document> documents,
            ArrayList<Officer> officers,
            ArrayList<VerificationLog> logs) {

        this.users = users;
        this.documents = documents;
        this.officers = officers;
        this.logs = logs;
    }

    // Add User
    public void addUser(User u) {
        users.add(u);
    }

    // Find User
    public User findUser(String userId) throws UserNotFoundException {
        for (User u : users) {
            if (u.getUserId().equals(userId)) {
                return u;
            }
        }
        throw new UserNotFoundException("User not found.");
    }

    // Register Officer
    public void registerOfficer(Officer o) {
        officers.add(o);
    }

    // Find Officer
    public Officer findOfficer(String officerId)
            throws OfficerNotFoundException {

        for (Officer o : officers) {
            if (o.getOfficerId().equals(officerId)) {
                return o;
            }
        }

        throw new OfficerNotFoundException("Officer not found.");
    }

    // Upload Document
    public void uploadDocument(Document d)
            throws UserNotFoundException {

        findUser(d.getUserId());

        d.setStatus("PENDING");

        documents.add(d);
    }

    // Find Document
    public Document findDocument(String documentId)
            throws DocumentNotFoundException {

        for (Document d : documents) {
            if (d.getDocumentId().equals(documentId)) {
                return d;
            }
        }

        throw new DocumentNotFoundException("Document not found.");
    }

    // Assign Officer
    public void assignOfficer(String documentId, String officerId)
            throws DocumentNotFoundException,
            OfficerNotFoundException,
            InvalidVerificationException {

        Document d = findDocument(documentId);

        findOfficer(officerId);

        if (d.getAssignedOfficerId() != null) {
            throw new InvalidVerificationException(
                    "Officer already assigned.");
        }

        d.setAssignedOfficerId(officerId);

        d.setStatus("UNDER_REVIEW");
    }

    // Update Status
    public void updateStatus(String documentId, String newStatus)
            throws DocumentNotFoundException,
            InvalidVerificationException {

        Document d = findDocument(documentId);

        String current = d.getStatus();

        if (current.equals("VERIFIED")
                && newStatus.equals("UNDER_REVIEW")) {

            throw new InvalidVerificationException(
                    "Invalid Status Transition");
        }

        if (current.equals("REJECTED")
                && newStatus.equals("PENDING")) {

            throw new InvalidVerificationException(
                    "Invalid Status Transition");
        }

        d.setStatus(newStatus);
    }

    // Add Verification Log
    public void addVerificationLog(String logId,
            String documentId,
            String officerId,
            String date,
            String notes)
            throws InvalidVerificationException,
            DocumentNotFoundException {

        if (notes == null || notes.trim().isEmpty()) {
            throw new InvalidVerificationException(
                    "Notes cannot be empty.");
        }

        findDocument(documentId);

        VerificationLog log = new VerificationLog(
                logId,
                documentId,
                officerId,
                date,
                notes);

        logs.add(log);
    }

    // Get Logs
    public ArrayList<VerificationLog> getLogsForDocument(
            String documentId) {

        ArrayList<VerificationLog> result = new ArrayList<>();

        for (VerificationLog log : logs) {
            if (log.getDocumentId().equals(documentId)) {
                result.add(log);
            }
        }

        return result;
    }

    // Generate Report
    public String generateVerificationReport(String documentId) {

        try {

            Document d = findDocument(documentId);

            String report = "";

            report += "\n========== DOCUMENT REPORT ==========\n";
            report += "Document ID : " + d.getDocumentId() + "\n";
            report += "User ID     : " + d.getUserId() + "\n";
            report += "File Name   : " + d.getFileName() + "\n";
            report += "Document    : " + d.getDocType() + "\n";
            report += "Status      : " + d.getStatus() + "\n";
            report += "Officer ID  : " + d.getAssignedOfficerId() + "\n";

            report += "\n------ Verification Logs ------\n";

            for (VerificationLog log : logs) {
                if (log.getDocumentId().equals(documentId)) {

                    report += "Log ID : " + log.getLogId() + "\n";
                    report += "Officer : " + log.getOfficerId() + "\n";
                    report += "Date : " + log.getDate() + "\n";
                    report += "Notes : " + log.getNotes() + "\n";
                    report += "-----------------------------\n";
                }
            }

            return report;

        } catch (Exception e) {
            return e.getMessage();
        }
    }

}