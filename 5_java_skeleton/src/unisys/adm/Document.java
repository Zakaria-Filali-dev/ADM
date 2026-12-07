package unisys.adm;

/** A file attached to an application. Its life depends on the application (composition). */
public class Document {

    private final DocumentType type;
    private final String fileName;
    private boolean verified;

    public Document(DocumentType type, String fileName) {
        this.type = type;
        this.fileName = fileName;
        this.verified = false;
    }

    /** F2: an officer checked that the document is valid. */
    public void verify() { verified = true; }

    public boolean isVerified() { return verified; }

    public DocumentType getType() { return type; }

    public String getFileName() { return fileName; }
}
