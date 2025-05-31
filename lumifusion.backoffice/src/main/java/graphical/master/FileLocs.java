package graphical.master;

public enum FileLocs {
    LOGIN("/GUI/login-view.fxml", 373, 472),
    MAIN("/GUI/main-menu-view.fxml", 1202, 727),
    AUTH("/GUI/authenticate-operation-view.fxml", 515, 307),
    CUSTOMERS("/GUI/main-costumers-view.fxml", 1202, 727),
    DRONES("/GUI/main-drone-view.fxml", 1202, 727),
    AUDIT("/GUI/main-audit-view.fxml", 1202, 727),
    USERS("/GUI/main-users-view.fxml", 1202, 727),
    ADD_COSTUMER("/GUI/addCustomer-view.fxml", 400, 700),
    ADD_USER("/GUI/addUser-view.fxml", 400, 300),
    ADD_REP("/GUI/addRep-view.fxml", 417, 474),
    ADD_DRONE("/GUI/addDrone-view.fxml", 794, 388),
    ADD_MODEL("/GUI/addDroneModel-view.fxml", 430, 630),
    SHOW("/GUI/main-shows-view.fxml", 1202, 727),
    ADD_SHOW_REQUEST("/GUI/addShowRequest-view.fxml", 1082, 859),
    EDIT_SHOW_REQUEST("/GUI/editShowRequest-view.fxml", 1082, 859),
    FIGURE("/GUI/main-figure-view.fxml", 1202, 727),
    ADD_CATEGORY("/GUI/addCategory-view.fxml", 430, 189),
    ADD_FIGURE("/GUI/addFigure-view.fxml", 417, 628),
    EDIT_FIGURE("/GUI/editFigure-view.fxml", 417, 628),
    EDIT_PHONE("/GUI/editPhone-view.fxml", 455, 189),
    EDIT_MAIL("/GUI/editMail-view.fxml", 455, 189),
    EDIT_CATEGORY("/GUI/editCat-view.fxml", 455, 189),
    ADD_SHOW_PROPOSAL("/GUI/addShowProposal-view.fxml", 677, 743),
    ADD_VIDEO_PROPOSAL("/GUI/addVideoProposal-view.fxml", 455, 189),
    ADD_DRONE_LANGUAGE("/GUI/addLanguage-view.fxml", 503, 281);

    private final String path;
    private final int i1;
    private final int i2;

    FileLocs(String path, int i1, int i2) {
        this.path = path;
        this.i1 = i1;
        this.i2 = i2;
    }

    public String getPath() {
        return path;
    }

    public int getI1() {
        return i1;
    }

    public int getI2() {
        return i2;
    }
}
