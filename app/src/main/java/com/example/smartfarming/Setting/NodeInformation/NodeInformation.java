package com.example.smartfarming.Setting.NodeInformation;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ListView;

import com.example.smartfarming.Model.s.NodeActuator;
import com.example.smartfarming.Model.s.NodeRoot;
import com.example.smartfarming.Model.s.NodeSensor;
import com.example.smartfarming.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NodeInformation extends Fragment {

    DatabaseReference myRef;
    ValueEventListener valueEventListener;
    CustomNodeInformation adapter;
    List<NodeSensor> nodeList = new ArrayList<>();
    List<NodeActuator> nodeActuatorList = new ArrayList<>();
    List<NodeRoot> nodeRoot = new ArrayList<>();
    List<Object> tempAllNodes = new ArrayList<>();
    List<Object> listAllNodes = new ArrayList<>();
    List<Long> idList = new ArrayList<>();
    ListView lvNodeInformation;
    AutoCompleteTextView autoCompleteSearch;
    ArrayAdapter<Long> searchId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_node_information, container, false);
        lvNodeInformation = view.findViewById(R.id.listViewNodeInformation);
        autoCompleteSearch = view.findViewById(R.id.autoCompleteSearch);
        if (myRef != null && valueEventListener != null) {
            myRef.removeEventListener(valueEventListener);
        }

        myRef = FirebaseDatabase.getInstance().getReference("nodes");
        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                nodeList.clear();
                nodeActuatorList.clear();
                nodeRoot.clear();
                idList.clear();

                for (DataSnapshot nodeSnapshot : snapshot.getChildren()) {
                    String nodeName = nodeSnapshot.getKey();
                    Long id = nodeSnapshot.child("id").getValue(Long.class);

                    if(nodeName != null && nodeName.startsWith("ACTUATOR")){
                        if (id != null) {
                            Long stnode = nodeSnapshot.child("stnode").getValue(Long.class);

                            Map<String, Long> pumps = new HashMap<>();
                            for (DataSnapshot pumpSnapshot : nodeSnapshot.getChildren()) {
                                String key = pumpSnapshot.getKey();
                                if (key != null && key.startsWith("stpump")) {
                                    Long value = pumpSnapshot.getValue(Long.class);
                                    String pumpName = key.replace("st", "");
                                    pumps.put(pumpName, value);
                                }
                            }

                            NodeActuator node = new NodeActuator();
                            node.nodeName = nodeName;
                            node.id = id;
                            node.stnode = stnode;
                            node.pumps = pumps;

                            nodeActuatorList.add(node);
                            idList.add(id);
                        }
                    }
                    else if (nodeName != null && nodeName.startsWith("SENSOR")) {
                        Long statusNode = nodeSnapshot.child("stnode").getValue(Long.class);
                        Long enable = nodeSnapshot.child("enable").getValue(Long.class);
                        DataSnapshot stsensorSnapshot = nodeSnapshot.child("stsensor");
                        Long statusTemp = stsensorSnapshot.child("tmp").getValue(Long.class);
                        Long statusHum = stsensorSnapshot.child("hum").getValue(Long.class);
                        Long statusSoil = stsensorSnapshot.child("som").getValue(Long.class);
                        Long statusLight = stsensorSnapshot.child("lux").getValue(Long.class);

                        if (nodeName != null && id != null) {
                            NodeSensor node = new NodeSensor(nodeName, id, statusNode, statusTemp, statusHum, statusSoil, statusLight, enable);
                            nodeList.add(node);
                            idList.add(id);
                        }
                    }
                    else{
                        if(nodeActuatorList != null && id != null){
                            NodeRoot node = new NodeRoot(nodeName, id);
                            nodeRoot.add(node);
                            idList.add(id);
                        }
                    }
                }
                tempAllNodes.clear();
                tempAllNodes.addAll(nodeList);
                tempAllNodes.addAll(nodeActuatorList);
                tempAllNodes.addAll(nodeRoot);
                listAllNodes.clear();
                listAllNodes.addAll(tempAllNodes);
                
                if (adapter == null) {
                    adapter = new CustomNodeInformation(requireContext(), R.layout.custom_listview_node_information, listAllNodes);
                    lvNodeInformation.setAdapter(adapter);
                } else {
                    adapter.notifyDataSetChanged();
                }

                if (searchId == null) {
                    searchId = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, idList);
                    autoCompleteSearch.setAdapter(searchId);
                } else {
                    searchId.notifyDataSetChanged();
                }

                autoCompleteSearch.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {

                        String search = s.toString().trim();
                        List<Object> filteredList = new ArrayList<>();

                        if (search.isEmpty()) {
                            filteredList.addAll(tempAllNodes);
                        } else {
                            try {
                                Long inputId = Long.parseLong(search);

                                for (Object obj : listAllNodes) {
                                    Long id = null;

                                    if (obj instanceof NodeSensor) {
                                        id = ((NodeSensor) obj).getId();
                                    } else if (obj instanceof NodeActuator) {
                                        id = ((NodeActuator) obj).getId();
                                    } else if (obj instanceof NodeRoot) {
                                        id = ((NodeRoot) obj).getId();
                                    }

                                    if (id != null && id.toString().startsWith(search)) {
                                        //id.toString().contains(search) Dùng khi muốn tìm kiếm node có số cần tìm
                                        filteredList.add(obj);
                                    }
                                }

                            } catch (NumberFormatException e) {
                            }
                        }
                        adapter.updateData(filteredList);
                    }
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void afterTextChanged(Editable s) {}
                });
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };
        myRef.addValueEventListener(valueEventListener);
        return view;
    }
}
