package gr.softeng.team16.domain;

public class Card {

    private String number;

    private int cvv;

    private String date;

    public Card(String number,int cvv,String date){

        this.number = number;
        this.cvv = cvv;
        this.date = date;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public int getCvv() {
        return cvv;
    }

    public void setCvv(int cvv) {
        this.cvv = cvv;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
