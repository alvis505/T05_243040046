package T04_243040046.inventaris;

public class PersistensiException extends RuntimeException {
    public PersistensiException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }

    public PersistensiException(String pesan) {
        super(pesan);
    }
}