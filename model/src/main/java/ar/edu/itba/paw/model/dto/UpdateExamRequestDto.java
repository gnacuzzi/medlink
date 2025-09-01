package ar.edu.itba.paw.model.dto;

public class UpdateExamRequestDto {
    private String description;
    private String type;

    public UpdateExamRequestDto() {
    }

    public UpdateExamRequestDto(String description, String type) {
        this.description = description;
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
