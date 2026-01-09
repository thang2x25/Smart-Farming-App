package com.example.smartfarming.Model.s;

public class NodeSensor {
    public String nodeName;
    private Long id;
    public Long statusNode, enableNode;
    public Long statusTemp, statusHum, statusSoil, statusLight;

    public NodeSensor(){

    }
    public NodeSensor(String nodeName, Long id, Long statusNode, Long statusTemp, Long statusHum, Long statusSoil, Long statusLight, Long enableNode) {
        this.nodeName = nodeName;
        this.id = id;
        this.statusNode = statusNode;
        this.statusTemp = statusTemp;
        this.statusHum = statusHum;
        this.statusSoil = statusSoil;
        this.statusLight = statusLight;
        this.enableNode = enableNode;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStatusNode() {
        return statusNode;
    }

    public void setStatusNode(Long statusNode) {
        this.statusNode = statusNode;
    }

    public Long getStatusHum() {
        return statusHum;
    }

    public void setStatusHum(Long statusHum) {
        this.statusHum = statusHum;
    }

    public Long getStatusTemp() {
        return statusTemp;
    }

    public void setStatusTemp(Long statusTemp) {
        this.statusTemp = statusTemp;
    }

    public Long getStatusSoil() {
        return statusSoil;
    }

    public void setStatusSoil(Long statusSoil) {
        this.statusSoil = statusSoil;
    }

    public Long getStatusLight() {
        return statusLight;
    }

    public void setStatusLight(Long statusLight) {
        this.statusLight = statusLight;
    }

    public Long getEnableNode() {
        return enableNode;
    }

    public void setEnableNode(Long enableNode) {
        this.enableNode = enableNode;
    }
}
