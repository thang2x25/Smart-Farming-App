package com.example.smartfarming.Setting.NodeInformation;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.smartfarming.Model.s.NodeActuator;
import com.example.smartfarming.Model.s.NodeRoot;
import com.example.smartfarming.Model.s.NodeSensor;
import com.example.smartfarming.R;

import java.util.List;
import java.util.Map;

public class CustomNodeInformation extends ArrayAdapter<Object> {

    private Context context;
    private List<Object> nodeList;
    private LayoutInflater inflater;
    private int resource;

    public CustomNodeInformation(Context context, int resource, List<Object> objects){
        super(context, resource, objects);
        this.context = context;
        this.resource = resource;
        this.nodeList = objects;
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null){
            convertView = inflater.inflate(resource, parent, false);
            holder = new ViewHolder();
            holder.textViewNameNode = convertView.findViewById(R.id.textViewNameNode);
            holder.textViewIdNode = convertView.findViewById(R.id.textViewIdNode);
            holder.textViewStatusNode = convertView.findViewById(R.id.textViewStatusNode);
            holder.textViewStatusTemp = convertView.findViewById(R.id.textViewStatusTemp);
            holder.textViewStatusHum = convertView.findViewById(R.id.textViewStatusHum);
            holder.textViewStatusSoil = convertView.findViewById(R.id.textViewStatusSoil);
            holder.textViewStatusLight = convertView.findViewById(R.id.textViewStatusLight);
            holder.textViewEnable = convertView.findViewById(R.id.textViewEnable);
            holder.textViewSensorStatus = convertView.findViewById(R.id.textViewSensorStatus);

            convertView.setTag(holder);
        }
        else {
            holder = (ViewHolder) convertView.getTag();
        }

        holder.textViewNameNode.setVisibility(View.VISIBLE);
        holder.textViewIdNode.setVisibility(View.VISIBLE);
        holder.textViewStatusNode.setVisibility(View.VISIBLE);
        holder.textViewSensorStatus.setVisibility(View.VISIBLE);

        holder.textViewStatusTemp.setVisibility(View.VISIBLE);
        holder.textViewStatusHum.setVisibility(View.VISIBLE);
        holder.textViewStatusSoil.setVisibility(View.VISIBLE);
        holder.textViewStatusLight.setVisibility(View.VISIBLE);
        holder.textViewEnable.setVisibility(View.VISIBLE);

        Object item = nodeList.get(position);

        if (item instanceof NodeSensor) {
            NodeSensor node = (NodeSensor) item;

            holder.textViewNameNode.setText(node.getNodeName());
            holder.textViewIdNode.setText("Id: " + node.getId());

            if (node.getStatusNode() != null && node.getStatusNode() == 1) {
                holder.textViewStatusNode.setText("Active");
                holder.textViewStatusNode.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_active, 0, 0, 0
                );
            }
            else {
                holder.textViewStatusNode.setText("Inactive");
                holder.textViewStatusNode.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_deactive, 0, 0, 0
                );
            }

            if (node.getStatusTemp() != null && node.getStatusTemp() == 1) {
                holder.textViewStatusTemp.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_active, 0, 0, 0
                );
            }
            else {
                holder.textViewStatusTemp.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_deactive, 0, 0, 0
                );
            }

            if (node.getStatusHum() != null && node.getStatusHum() == 1) {
                holder.textViewStatusHum.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_active, 0, 0, 0
                );
            }
            else {
                holder.textViewStatusHum.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_deactive, 0, 0, 0
                );
            }

            if (node.getStatusSoil() != null && node.getStatusSoil() == 1) {
                holder.textViewStatusSoil.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_active, 0, 0, 0
                );
            }
            else {
                holder.textViewStatusSoil.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_deactive, 0, 0, 0
                );
            }

            if (node.getStatusLight() != null && node.getStatusLight() == 1) {
                holder.textViewStatusLight.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_active, 0, 0, 0
                );
            }
            else {
                holder.textViewStatusLight.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_deactive, 0, 0, 0
                );
            }

            if (node.getEnableNode() != null && node.getEnableNode() == 1) {
                holder.textViewEnable.setText("Enable");
                holder.textViewEnable.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_active, 0, 0, 0
                );
            }
            else {
                holder.textViewEnable.setText("Disable");
                holder.textViewEnable.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_deactive, 0, 0, 0
                );
            }
        }

        else if (item instanceof NodeActuator) {
            NodeActuator node = (NodeActuator) item;

            holder.textViewNameNode.setText(node.getNodeName());
            holder.textViewIdNode.setText("Id: " + node.getId());

            holder.textViewSensorStatus.setText("Actuators Status");
            holder.textViewSensorStatus.setVisibility(View.VISIBLE);

            holder.textViewStatusTemp.setVisibility(View.GONE);
            holder.textViewStatusHum.setVisibility(View.GONE);
            holder.textViewStatusSoil.setVisibility(View.GONE);
            holder.textViewStatusLight.setVisibility(View.GONE);
            holder.textViewEnable.setVisibility(View.GONE);

            if (node.getStnode() != null && node.getStnode() == 1) {
                holder.textViewStatusNode.setText("On");
                holder.textViewStatusNode.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_active, 0, 0, 0
                );
            }
            else {
                holder.textViewStatusNode.setText("Off");
                holder.textViewStatusNode.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.status_deactive, 0, 0, 0
                );
            }

            // Hiển thị động các pumps
            Map<String, Long> pumps = node.getPumps();
            if (pumps != null) {
                int index = 0;
                TextView[] pumpViews = {
                        holder.textViewStatusTemp,
                        holder.textViewStatusHum,
                        holder.textViewStatusSoil,
                        holder.textViewStatusLight
                };

                for (Map.Entry<String, Long> entry : pumps.entrySet()) {
                    if (index >= pumpViews.length) break;

                    String pumpName = entry.getKey();
                    Long status = entry.getValue();
                    TextView targetView = pumpViews[index];

                    targetView.setVisibility(View.VISIBLE);
                    targetView.setText(pumpName);

                    if (status != null && status == 1) {
                        targetView.setCompoundDrawablesWithIntrinsicBounds(
                                R.drawable.status_active, 0, 0, 0
                        );
                    }
                    else {
                        targetView.setCompoundDrawablesWithIntrinsicBounds(
                                R.drawable.status_deactive, 0, 0, 0
                        );
                    }

                    index++;
                }
            }
        }

        else if (item instanceof NodeRoot) {
            NodeRoot node = (NodeRoot) item;

            holder.textViewNameNode.setText(node.getNodeName());
            holder.textViewIdNode.setText("Id: " + node.getId());

            holder.textViewStatusNode.setText("Inactive");
            holder.textViewStatusNode.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.status_deactive, 0, 0, 0
            );

            holder.textViewSensorStatus.setVisibility(View.GONE);
            holder.textViewStatusTemp.setVisibility(View.GONE);
            holder.textViewStatusHum.setVisibility(View.GONE);
            holder.textViewStatusSoil.setVisibility(View.GONE);
            holder.textViewStatusLight.setVisibility(View.GONE);
            holder.textViewEnable.setVisibility(View.GONE);
        }

        return convertView;
    }

    public void updateData(List<Object> newList){
        nodeList.clear();
        nodeList.addAll(newList);
        notifyDataSetChanged();
    }

    public static class ViewHolder {
        TextView textViewNameNode, textViewIdNode, textViewStatusNode,
                textViewStatusTemp, textViewStatusHum, textViewStatusSoil,
                textViewStatusLight, textViewEnable, textViewSensorStatus;
    }
}

