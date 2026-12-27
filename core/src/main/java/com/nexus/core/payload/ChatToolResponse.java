package com.nexus.core.payload;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Uniform response contract for every chat tool.
 *
 * <p>Chat answers are meant to be read by a person and, after approval, shared with a conversation
 * that may contain other organizations. The envelope therefore carries only display-ready facts,
 * a disclosure level, and a small number of items — never a raw page of entities.
 *
 * @param scope      which organization the answer belongs to
 * @param asOf       when the data was read
 * @param disclosure how far the answer may be shared
 * @param headline   one-line summary
 * @param facts      label/value pairs for the headline numbers
 * @param items      at most a handful of compact rows
 * @param truncated  whether more rows exist than were returned
 * @param nextHint   a suggested follow-up question
 */
public record ChatToolResponse(
        Scope scope,
        Instant asOf,
        Disclosure disclosure,
        String headline,
        List<Fact> facts,
        List<Item> items,
        boolean truncated,
        String nextHint) {

    public enum Disclosure {
        /** Contains data that must not be shown to another organization. */
        ORG_ONLY,
        /** Safe to share inside the platform. */
        SHAREABLE,
        /** Only fields that the counterparty organization may legitimately see. */
        COUNTERPARTY_SAFE
    }

    public record Scope(Long orgId, String orgName, String orgType) {
    }

    public record Fact(String label, Object value) {
    }

    public record Item(
            String ref,
            String status,
            String date,
            String counterparty,
            String amount,
            String extra) {
    }

    public static Builder builder(Scope scope, Disclosure disclosure, String headline) {
        return new Builder(scope, disclosure, headline);
    }

    /** Small builder so each tool reads as a sequence of facts and items. */
    public static final class Builder {
        private final Scope scope;
        private final Disclosure disclosure;
        private final String headline;
        private final List<Fact> facts = new ArrayList<>();
        private final List<Item> items = new ArrayList<>();
        private boolean truncated;
        private String nextHint;

        private Builder(Scope scope, Disclosure disclosure, String headline) {
            this.scope = scope;
            this.disclosure = disclosure;
            this.headline = headline;
        }

        public Builder fact(String label, Object value) {
            facts.add(new Fact(label, value));
            return this;
        }

        public Builder item(Item item) {
            items.add(item);
            return this;
        }

        public Builder truncated(boolean truncated) {
            this.truncated = truncated;
            return this;
        }

        public Builder nextHint(String nextHint) {
            this.nextHint = nextHint;
            return this;
        }

        public ChatToolResponse build() {
            return new ChatToolResponse(scope, Instant.now(), disclosure, headline,
                    List.copyOf(facts), List.copyOf(items), truncated, nextHint);
        }
    }
}
