package com.example.smartfarming.Model.s;

import java.util.Map;

public class NodeActuator {
    public String nodeName;
    public Long id;
    public Long stnode;
    public Map<String, Long> pumps;

    public NodeActuator() {}

    public String getNodeName() {
        return nodeName;
    }

    public Long getId() {
        return id;
    }

    public Long getStnode() {
        return stnode;
    }

    public Map<String, Long> getPumps() {
        return pumps;
    }

    // Thêm setters để Firebase có thể deserialize
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setStnode(Long stnode) {
        this.stnode = stnode;
    }

    public void setPumps(Map<String, Long> pumps) {
        this.pumps = pumps;
    }
}
