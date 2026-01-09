package com.example.smartfarming.Setting.UserManagement;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.smartfarming.API.APIClient;
import com.example.smartfarming.API.RestAPI;
import com.example.smartfarming.Model.s.User;
import com.example.smartfarming.R;
import com.google.firebase.auth.FirebaseAuth;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.firebase.database.*;

public class CustomUserManagement extends ArrayAdapter<User> {
    private Context context;
    private List<User> userList;
    private LayoutInflater inflater;
    int resource;
    private RestAPI apiService;
    ValueEventListener valueEventListener;
    DatabaseReference myRef;

    public CustomUserManagement(Context context, int resource, List<User> objects){
        super(context, resource, objects);
        this.context = context;
        this.resource = resource;
        this.userList = objects;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent){
        ViewHolder holder;
        if(convertView == null){
            holder = new ViewHolder();
            convertView = inflater.inflate(R.layout.custom_listview_user_management, null);
            holder.tvMail = (TextView) convertView.findViewById(R.id.tvMail);
            holder.tvName = (TextView) convertView.findViewById(R.id.tvName);
            holder.tvRole = (TextView) convertView.findViewById(R.id.tvRole);
            holder.tvStatus = (TextView) convertView.findViewById(R.id.tvStatus);
            holder.tvJoinedDate = (TextView) convertView.findViewById(R.id.tvJoined);
            holder.tvLastLogin = (TextView) convertView.findViewById(R.id.tvLastLogin);
            holder.tvPopUp = (TextView) convertView.findViewById(R.id.textViewPopUp);
            convertView.setTag(holder);
        }
        else{
            holder = (ViewHolder) convertView.getTag();
        }
        User user = userList.get(position);

        holder.tvMail.setText(String.valueOf(user.getMail()));
        holder.tvName.setText(String.valueOf(user.getUsername()));

        holder.tvRole.setText(user.getIsAdmin() ? "Admin" : "User");
        holder.tvStatus.setText(String.valueOf(user.getStatus()));
        if(holder.tvStatus.getText().toString().equals("true")){
            holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_active, 0, 0, 0);
            holder.tvStatus.setText("Active");
        }
        else if(holder.tvStatus.getText().toString().equals("false")){
            holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_deactive, 0, 0, 0);
            holder.tvStatus.setText("Inactive");
        }
        holder.tvJoinedDate.setText(String.valueOf(user.getCreationTime()));
        holder.tvLastLogin.setText(String.valueOf(user.getLastSignInTime()));
        holder.tvPopUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PopupMenu popupMenu = new PopupMenu(context, holder.tvPopUp);
                popupMenu.getMenuInflater().inflate(R.menu.user_actions_menu, popupMenu.getMenu());

                popupMenu.setOnMenuItemClickListener(menuItem -> {
                    int id = menuItem.getItemId();
                    if(id == R.id.edit_role){
                        String mail = holder.tvMail.getText().toString();
                        dialogAdmin(mail, holder.tvRole);
                        return true;
                    }

                    if(id == R.id.edit_status){
                        String mail = holder.tvMail.getText().toString();
                        String status = holder.tvStatus.getText().toString();
                        dialogStatus(mail, status);
                        return true;
                    }
                    if(id == R.id.delete_user){
                        String mail = holder.tvMail.getText().toString();
                        dialogDelete(mail);
                        return true;
                    }
                    return false;
                });
                popupMenu.show();
            }
        });
        return convertView;
    }

    public class ViewHolder{
        TextView tvMail, tvName, tvRole, tvStatus, tvJoinedDate, tvLastLogin, tvPopUp;
    }

    private void dialogAdmin(String mail, TextView tvRole) {
        AlertDialog alertDialog = new AlertDialog.Builder(context)
                .setTitle("Quyền hạn")
                .setMessage("Thay đổi quyền cho " + mail + " thành ?")
                .setIcon(R.drawable.createadmin)
                .setPositiveButton("Thay đổi quyền", (dialog, which) -> {
                    FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
                    myRef = firebaseDatabase.getReference("authUsers");
                    Query query = myRef.orderByChild("mail").equalTo(mail);

                    query.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (!snapshot.exists()) return;
                            for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                                String uid = userSnapshot.getKey();
                                postTokenRole(uid, mail);
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) { }
                    });
                })
                .setNegativeButton("Thoát", (dialog, which) -> {})
                .create();
        alertDialog.show();
    }

    private void postTokenRole(String uid, String mail) {
        apiService = APIClient.getApiService();
        FirebaseAuth.getInstance().getCurrentUser().getIdToken(true)
                .addOnSuccessListener(result -> {
                    String IdToken = result.getToken();
                    Map<String, String> body = new HashMap<>();
                    body.put("targetUid", uid);
                    body.put("idToken", IdToken);

                    Call<User> call = apiService.createRole(body);
                    call.enqueue(new Callback<User>() {
                        @Override
                        public void onResponse(Call<User> call, Response<User> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(context, "Thay đổi quyền thành công", Toast.LENGTH_SHORT).show();

                                for (User u : userList) {
                                    if (u.getMail().equals(mail)) {
                                        u.setIsAdmin(!u.getIsAdmin());
                                        break;
                                    }
                                }

                                notifyDataSetChanged();
                            } else {
                                Toast.makeText(context, "Lỗi: " + response.code(), Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<User> call, Throwable t) {
                            Toast.makeText(context, "Không kết nối được server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                });
    }



    private void dialogDelete(String mail){
        //Log.d("CustomUserManagement", "dialogDelete called for: " + mail);
        AlertDialog alertDialog = new AlertDialog.Builder(context)
                .setTitle("Xóa User")
                .setMessage("Xóa User " + mail + " ?")
                .setIcon(R.drawable.delete_user_management)
                .setPositiveButton("Có",
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                //Log.d("CustomUserManagement", "Positive button clicked");
                                FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
                                myRef = firebaseDatabase.getReference("authUsers");
                                Query query = myRef.orderByChild("mail").equalTo(mail);

                                query.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        if (!snapshot.exists()) return;
                                        for (DataSnapshot userSnapshot: snapshot.getChildren()){
                                            String uid = userSnapshot.getKey();
                                            postTokenDelete(uid);
                                        }
                                    }
                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                    }
                                });
                            }
                        })
                .setNegativeButton("Không",
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which){

                            }
                        })
                .create();
        alertDialog.show();
    }

    private void postTokenDelete(String uid){
        apiService = APIClient.getApiService();
        FirebaseAuth.getInstance().getCurrentUser().getIdToken(true)
                .addOnSuccessListener(result -> {
                    String IdToken = result.getToken();
                    Map<String, String> body = new HashMap<>();
                    body.put("targetUid", uid);
                    body.put("idToken", IdToken);
                    Call<User> call = apiService.deleteUser(body);
                    call.enqueue(new Callback<User>() {
                        @Override
                        public void onResponse(Call<User> call, Response<User> response) {
                            if(response.isSuccessful()){

                                Toast.makeText(context, "Đã xóa User thành công", Toast.LENGTH_SHORT).show();
                            }
                            else {
                                Toast.makeText(context, "Lỗi: " + response.code() + " - " + response.message(), Toast.LENGTH_LONG).show();
                                try {
                                    Log.e("RetrofitError", response.errorBody().string());
                                }
                                catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                        @Override
                        public void onFailure(Call<User> call, Throwable t) {
                            //Log.e("RetrofitFail", t.getMessage(), t);
                            Toast.makeText(context, "Không kết nối được server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                });
    }

    private void dialogStatus(String mail, String status){
        //Log.d("CustomUserManagement", "dialogStatus called for: " + mail);
        Boolean status_cond = true;
        if(status.equals("Active")){
            status_cond = true;
        }
        else if(status.equals("Inactive")){
            status_cond = false;
        }
        String message = status_cond ? "Vô hiệu hóa User này ?" : "Kích hoạt lại User này ?";
        AlertDialog alertDialog = new AlertDialog.Builder(context)
                .setTitle("Thay đổi trạng thái")
                .setMessage(message)
                .setIcon(R.drawable.user_status)
                .setPositiveButton("Có",
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                //Log.d("CustomUserManagement", "Positive button clicked");
                                FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
                                myRef = firebaseDatabase.getReference("authUsers");
                                Query query = myRef.orderByChild("mail").equalTo(mail);

                                query.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        if (!snapshot.exists()) return;
                                        for (DataSnapshot userSnapshot: snapshot.getChildren()){
                                            String uid = userSnapshot.getKey();
                                            postTokenStatus(uid);
                                        }
                                    }
                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                    }
                                });
                            }
                        })
                .setNegativeButton("Không",
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        })
                .create();
        alertDialog.show();
    }

    private void postTokenStatus(String uid){
        apiService = APIClient.getApiService();
        FirebaseAuth.getInstance().getCurrentUser().getIdToken(true)
                .addOnSuccessListener(result -> {
                    String IdToken = result.getToken();
                    Map<String, String> body = new HashMap<>();
                    body.put("targetUid", uid);
                    body.put("idToken", IdToken);
                    Call<User> call = apiService.statusUser(body);
                    call.enqueue(new Callback<User>() {
                        @Override
                        public void onResponse(Call<User> call, Response<User> response) {
                            if(response.isSuccessful()){
                                Toast.makeText(context, "Thay đổi trạng thái User thành công", Toast.LENGTH_SHORT).show();

                            }
                            else {
                                Toast.makeText(context, "Lỗi: " + response.code() + " - " + response.message(), Toast.LENGTH_LONG).show();
                                try {
                                    Log.e("RetrofitError", response.errorBody().string());
                                }
                                catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                        @Override
                        public void onFailure(Call<User> call, Throwable t) {
                            //Log.e("RetrofitFail", t.getMessage(), t);
                            Toast.makeText(context, "Không kết nối được server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                });
    }
}
