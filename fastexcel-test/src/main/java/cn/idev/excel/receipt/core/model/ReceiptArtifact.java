package cn.idev.excel.receipt.core.model;

public class ReceiptArtifact {

    private final String filename;
    private final String mediaType;
    private final byte[] payload;

    public ReceiptArtifact(String filename, String mediaType, byte[] payload) {
        this.filename = filename;
        this.mediaType = mediaType;
        this.payload = payload;
    }

    public String getFilename() {
        return filename;
    }

    public String getMediaType() {
        return mediaType;
    }

    public byte[] getPayload() {
        return payload;
    }
}
