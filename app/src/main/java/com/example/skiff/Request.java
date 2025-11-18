package com.example.skiff;

public class Request {
    private int id;
    private String clientName;
    private String phone;
    private String deviceModel;
    private String problemDescription;
    private String requestType;
    private String date;
    private String time;
    private String status;
    private String completionDate;
    private String completionTime;

    public Request() {}

    public Request(String clientName, String phone, String deviceModel,
                   String problemDescription, String requestType,
                   String date, String time, String status) {
        this.clientName = clientName;
        this.phone = phone;
        this.deviceModel = deviceModel;
        this.problemDescription = problemDescription;
        this.requestType = requestType;
        this.date = date;
        this.time = time;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDeviceModel() { return deviceModel; }
    public void setDeviceModel(String deviceModel) { this.deviceModel = deviceModel; }

    public String getProblemDescription() { return problemDescription; }
    public void setProblemDescription(String problemDescription) { this.problemDescription = problemDescription; }

    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCompletionDate() { return completionDate; }
    public void setCompletionDate(String completionDate) { this.completionDate = completionDate; }

    public String getCompletionTime() { return completionTime; }
    public void setCompletionTime(String completionTime) { this.completionTime = completionTime; }
}