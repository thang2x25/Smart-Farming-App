package com.example.smartfarming.Model.s;

public class NodeRoot {
    public String nodeName;
    private long id;

    public NodeRoot() {
    }

    public NodeRoot(String nodeName, long id) {
        this.nodeName = nodeName;
        this.id = id;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}
