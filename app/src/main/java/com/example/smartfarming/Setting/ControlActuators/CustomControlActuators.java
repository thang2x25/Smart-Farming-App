package com.example.smartfarming.Setting.ControlActuators;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;

import com.example.smartfarming.R;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class CustomControlActuators extends ArrayAdapter<Object> {

    private Context context;
    private List<Object> nodeList;
    private LayoutInflater inflater;
    private int resource;

    private FirebaseDatabase database;

    private static final int COLOR_ON   = Color.parseColor("#4CAF50");
    private static final int COLOR_OFF  = Color.parseColor("#828282");
    private static final int COLOR_AUTO = Color.parseColor("#1976D2");

    public CustomControlActuators(Context context, int resource, List<Object> objects) {
        super(context, 0, objects);
        this.context = context;
        this.resource = resource;
        this.nodeList = objects;
        this.inflater = LayoutInflater.from(context);
        this.database = FirebaseDatabase.getInstance();
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        final boolean[] isProgrammaticChange = { false };
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(resource, parent, false);
            holder = new ViewHolder();
            holder.textViewSoilNow = convertView.findViewById(R.id.textViewSoilNow);
            holder.textViewPump = convertView.findViewById(R.id.textViewPump);
            holder.textViewOnOff = convertView.findViewById(R.id.textViewOnOff);
            holder.switchMode = convertView.findViewById(R.id.switchMode);
            holder.cardViewActuator = convertView.findViewById(R.id.cardViewActuator);
            holder.imageMode = convertView.findViewById(R.id.imageMode);
            convertView.setTag(holder);
        }
        else {
            holder = (ViewHolder) convertView.getTag();
        }

        database = FirebaseDatabase.getInstance();
        DatabaseReference myRef = database.getReference("data/ROOT/som");
        ValueEventListener valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                Object value = snapshot.getValue();
                if (value == null) {
                    return;
                }
                float soilValue;
                if (value instanceof Number) {
                    soilValue = ((Number) value).floatValue();
                }
                else {
                    return;
                }
                holder.textViewSoilNow.setText("Độ ẩm đất: " + soilValue);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };
        myRef.addListenerForSingleValueEvent(valueEventListener);

        String pumpName = nodeList.get(position).toString();
        int pumpIndex = position + 1;

        holder.textViewPump.setText("Máy bơm " + pumpIndex + " (" + pumpName + ")");
        DatabaseReference pumpRef = database.getReference("parameters/control_mode/pump" + pumpIndex);
        int cachedState = restorePreferences(pumpName);
        if (cachedState != -1) {
            updateUI(holder, cachedState);
        }
        pumpRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;
                Integer state = snapshot.getValue(Integer.class);
                if (state == null) return;
                savePreferences(pumpName, state);
                updateUI(holder, state);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        holder.switchMode.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isProgrammaticChange[0]) return;
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Điều khiển bơm");
            if (isChecked) {
                builder.setMessage("Bạn có muốn chuyển sang chế độ tự động cho máy bơm " + pumpIndex + " không?");
            }
            else {
                builder.setMessage("Bạn có muốn chuyển sang chế độ thủ công cho máy bơm " + pumpIndex + " không?");
            }
            builder.setPositiveButton("Có", (dialog, which) -> {
                int newState = isChecked ? 0 : 2;
                pumpRef.setValue(newState);
                savePreferences(pumpName, newState);
                isProgrammaticChange[0] = true;
                updateUI(holder, newState);
                isProgrammaticChange[0] = false;
                holder.imageMode.setImageResource(R.drawable.valve_on);
            });

            builder.setNegativeButton("Không", (dialog, which) -> {
                int oldState = restorePreferences(pumpName);
                isProgrammaticChange[0] = true;
                updateUI(holder, oldState);
                isProgrammaticChange[0] = false;
            });
            builder.show();
        });

        holder.cardViewActuator.setOnClickListener(v -> {
            int state = restorePreferences(pumpName);
            if (state == 0) {
                holder.switchMode.setChecked(true);
                holder.cardViewActuator.setClickable(true);
                holder.textViewOnOff.setText("BƠM ĐANG Ở CHẾ ĐỘ TỰ ĐỘNG");
                holder.textViewOnOff.setBackgroundColor(COLOR_AUTO);
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Điều khiển bơm");

            if (state == 2) {
                builder.setMessage("Bạn có muốn bật máy bơm " + pumpIndex + " không?");
            }
            else {
                builder.setMessage("Bạn có muốn tắt máy bơm " + pumpIndex + " không?");
            }
            builder.setPositiveButton("Có", (dialog, which) -> {
                int newState = (state == 2) ? 1 : 2;
                pumpRef.setValue(newState);
                savePreferences(pumpName, newState);
                updateUI(holder, newState);
            });
            builder.setNegativeButton("Không", null);
            builder.show();
        });
        return convertView;
    }

    static class ViewHolder {
        TextView textViewSoilNow, textViewPump, textViewOnOff;
        SwitchMaterial switchMode;
        CardView cardViewActuator;
        ImageView imageMode;
    }

    private void updateUI(ViewHolder holder, int state) {

        if (state == 1) {
            holder.imageMode.setImageResource(R.drawable.valve_on);
        }
        else {
            holder.imageMode.setImageResource(R.drawable.valve_off);
        }

        if (state == 0) {
            holder.switchMode.setChecked(true);
            holder.cardViewActuator.setClickable(false);
            holder.textViewOnOff.setText("BƠM ĐANG Ở CHẾ ĐỘ TỰ ĐỘNG");
            holder.textViewOnOff.setBackgroundColor(COLOR_AUTO);

        }
        else if (state == 1) {
            holder.switchMode.setChecked(false);
            holder.cardViewActuator.setClickable(true);
            holder.textViewOnOff.setText("BƠM ĐÃ ĐƯỢC BẬT");
            holder.textViewOnOff.setBackgroundColor(COLOR_ON);

        }
        else {
            holder.switchMode.setChecked(false);
            holder.cardViewActuator.setClickable(true);
            holder.textViewOnOff.setText("BƠM ĐÃ ĐƯỢC TẮT");
            holder.textViewOnOff.setBackgroundColor(COLOR_OFF);
        }
    }

    private void savePreferences(String key, int state) {
        SharedPreferences prefs = context.getSharedPreferences("Save", Context.MODE_PRIVATE);
        prefs.edit().putInt(key, state).apply();
    }

    private int restorePreferences(String key) {
        SharedPreferences prefs = context.getSharedPreferences("Save", Context.MODE_PRIVATE);
        try {
            return prefs.getInt(key, -1);
        }
        catch (ClassCastException e) {
            boolean oldValue = prefs.getBoolean(key, false);
            int newState = oldValue ? 1 : 2;
            prefs.edit().putInt(key, newState).apply();
            return newState;
        }
    }
}
