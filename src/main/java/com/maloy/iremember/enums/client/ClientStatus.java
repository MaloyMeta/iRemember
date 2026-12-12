package com.maloy.iremember.enums.client;

public enum ClientStatus {
    NEW,
    LEAD,           // potential client, not confirmed yet
    NEGOTIATION,    // terms are being negotiated
    ACTIVE,         // active client, work in progress
    ON_HOLD,        // temporarily paused (e.g. waiting for payment or a decision)
    COMPLETED,      // project completed successfully
    CANCELLED,      // cancelled (client declined or the deal fell through)
    ARCHIVED        // archived client, no longer active
}
