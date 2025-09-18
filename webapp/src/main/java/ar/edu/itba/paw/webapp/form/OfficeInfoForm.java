package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Size;

public class OfficeInfoForm {
    @Size(max = 255, message = "{officeForm.address.tooLong}")
    private String address;
    
    @Size(max = 100, message = "{officeForm.city.tooLong}")
    private String city;
    
    @Size(max = 20, message = "{officeForm.postalCode.tooLong}")
    private String postalCode;
    
    @Size(max = 100, message = "{officeForm.country.tooLong}")
    private String country;

    public OfficeInfoForm() {
        // Default constructor
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    

}
