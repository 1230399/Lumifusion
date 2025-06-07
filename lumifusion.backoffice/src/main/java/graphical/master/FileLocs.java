package graphical.master;

public enum FileLocs {
    LOGIN("/GUI/login-view.fxml", 373, 472),
    MAIN("/GUI/main-menu-view.fxml", 1202, 727),
    CALENDAR("/GUI/main-calendar-view.fxml", 1202, 727),
    AUTH("/GUI/authenticate-operation-view.fxml", 515, 307),
    CUSTOMERS("/GUI/main-costumers-view.fxml", 1202, 727),
    DRONES("/GUI/main-drone-view.fxml", 1202, 727),
    AUDIT("/GUI/main-audit-view.fxml", 1202, 727),
    USERS("/GUI/main-users-view.fxml", 1202, 727),
    ADD_COSTUMER("/GUI/addCustomer-view.fxml", 452, 701),
    ADD_USER("/GUI/addUser-view.fxml", 400, 300),
    ADD_REP("/GUI/addRep-view.fxml", 417, 361),
    ADD_DRONE("/GUI/addDrone-view.fxml", 794, 441),
    ADD_MODEL("/GUI/addDroneModel-view.fxml", 471, 358),
    SHOW("/GUI/main-shows-view.fxml", 1202, 727),
    ADD_SHOW_REQUEST("/GUI/addShowRequest-view.fxml", 931, 684),
    EDIT_SHOW_REQUEST("/GUI/editShowRequest-view.fxml", 1016, 659),
    FIGURE("/GUI/main-figure-view.fxml", 1202, 727),
    ADD_CATEGORY("/GUI/addCategory-view.fxml", 430, 189),
    ADD_FIGURE("/GUI/addFigure-view.fxml", 417, 628),
    EDIT_FIGURE("/GUI/editFigure-view.fxml", 417, 628),
    EDIT_PHONE("/GUI/editPhone-view.fxml", 455, 189),
    EDIT_MAIL("/GUI/editMail-view.fxml", 455, 189),
    EDIT_CATEGORY("/GUI/editCat-view.fxml", 455, 189),
    ADD_SHOW_PROPOSAL("/GUI/addShowProposal-view.fxml", 639, 711),
    ADD_VIDEO_PROPOSAL("/GUI/addVideoProposal-view.fxml", 455, 189),
    ADD_DRONE_LANGUAGE("/GUI/addLanguage-view.fxml", 503, 281),
    ADD_FIGURE_PROPOSAL("/GUI/addFigureProposal-view.fxml", 700, 600),
    MAINTENANCE("/GUI/selectMaintenanceType-view.fxml", 466, 189),
    CUSTOMER_STATUS("/GUI/changeStatus-view.fxml", 466, 189),
    ADD_MAINTENANCE("/GUI/addMaintenanceType-view.fxml", 430, 263),
    EDIT_MAINTENANCE("/GUI/editMaintenanceType-view.fxml", 430, 263),
    ADD_MODEL_PROPOSAL("/GUI/addDroneModelProposal-view.fxml", 500, 452),
    ADD_DSLPLUGIN("/GUI/addFigurePlugin-view.fxml", 496, 210),
    ADD_TEMPLATE("/GUI/addTemplate-view.fxml", 430, 263);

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
