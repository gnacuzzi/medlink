package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class OfficeInfoForm {
    @NotBlank(message = "{validation.address.required}")
    @Size(max = 200, message = "{validation.address.size}")
    private String address;

    @NotBlank(message = "{validation.city.required}")
    @Size(max = 100, message = "{validation.city.size}")
    private String city;

    @NotBlank(message = "{validation.postalCode.required}")
    @Pattern(regexp = "^[1-9][0-9]{3}$", message = "{validation.postalCode.invalid}")
    private String postalCode;

    @NotBlank(message = "{validation.country.required}")
    @Size(max = 100, message = "{validation.country.size}")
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
