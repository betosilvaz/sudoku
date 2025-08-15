package models;

public enum GameStatusEnum {
    NON_STARTED ("não iniciado"),
    INCOMPLETE ("imcompleto"),
    COMPLETE ("completo");

    private String label;

    GameStatusEnum(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
