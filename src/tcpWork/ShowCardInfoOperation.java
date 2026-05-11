package tcpWork;
// Операція для отримання повної інформації про картку
public class ShowCardInfoOperation extends CardOperation {
    private String serNum;
    public ShowCardInfoOperation(String serNum) { this.serNum = serNum; }
    public ShowCardInfoOperation() {}
    public String getSerNum() { return serNum; }
}