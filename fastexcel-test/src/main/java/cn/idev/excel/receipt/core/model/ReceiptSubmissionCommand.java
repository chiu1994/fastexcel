package cn.idev.excel.receipt.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReceiptSubmissionCommand {

    private final List<BusinessTypeSelection> selections;
    private final ReceiptArtifactType artifactType;

    public ReceiptSubmissionCommand(List<BusinessTypeSelection> selections, ReceiptArtifactType artifactType) {
        if (selections == null || selections.isEmpty()) {
            throw new IllegalArgumentException("At least one business type must be provided");
        }
        if (artifactType == null) {
            throw new IllegalArgumentException("Artifact type is required");
        }
        this.selections = Collections.unmodifiableList(new ArrayList<>(selections));
        this.artifactType = artifactType;
    }

    public List<BusinessTypeSelection> getSelections() {
        return selections;
    }

    public ReceiptArtifactType getArtifactType() {
        return artifactType;
    }

    public int expectedCount() {
        return selections.size();
    }
}
