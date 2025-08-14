package com.convert.htmltopdf.convert;

import java.util.List;

public class FormDowload {

    private List<String> listId;
    private List<TrafficDownload> trafficDownload;

    public List<String> getListId() {
        return listId;
    }

    public void setListId(List<String> listId) {
        this.listId = listId;
    }

    public List<TrafficDownload> getTrafficDownload() {
        return trafficDownload;
    }

    public FormDowload() {
    }

    public void setTrafficDownload(List<TrafficDownload> trafficDownload) {
        this.trafficDownload = trafficDownload;
    }

    public static class TrafficDownload{
        private String date;
        private List<TrafficError> trafficList;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public List<TrafficError> getTrafficList() {
            return trafficList;
        }

        public void setTrafficList(List<TrafficError> trafficList) {
            this.trafficList = trafficList;
        }
    }

    public static class TrafficError{
        private String vehicleType;
        private String licencePlate;
        private List<String> trafficId;

        public String getVehicleType() {
            return vehicleType;
        }

        public void setVehicleType(String vehicleType) {
            this.vehicleType = vehicleType;
        }

        public String getLicencePlate() {
            return licencePlate;
        }

        public void setLicencePlate(String licencePlate) {
            this.licencePlate = licencePlate;
        }

        public List<String> getTrafficId() {
            return trafficId;
        }

        public void setTrafficId(List<String> trafficId) {
            this.trafficId = trafficId;
        }
    }
}
