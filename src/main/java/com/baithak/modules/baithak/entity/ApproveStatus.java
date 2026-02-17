package com.baithak.modules.baithak.entity;

/**
 * Approval status enum for Baithak registration workflow.
 * Pending → Approved | Rejected
 * Approved → Deactive
 * Rejected → Pending (resubmit)
 */
public enum ApproveStatus {
    Pending,
    Approved,
    Rejected,
    Deactive
}
