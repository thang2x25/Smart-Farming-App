package com.example.smartfarming.Setting.UserManagement;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import com.example.smartfarming.Model.s.User;
import com.example.smartfarming.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class UserMangement extends Fragment {

    DatabaseReference myRef;
    ValueEventListener valueEventListener;
    CustomUserManagement adapter;
    List<User> userList = new ArrayList<>();
    List<String> usernameList = new ArrayList<>();
    ListView lvUserManagement;
    AutoCompleteTextView autoCompleteSearch;
    ArrayAdapter<String> searchName;
    LinearLayout adminContent, noPermissionLayout;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_user_mangement, container, false);
        lvUserManagement = view.findViewById(R.id.listviewUserManagement);
        autoCompleteSearch = view.findViewById(R.id.autoCompleteSearch);
        adminContent = view.findViewById(R.id.adminContent);
        noPermissionLayout = view.findViewById(R.id.noPermissionLayout);
        adminContent.setVisibility(View.GONE);
        noPermissionLayout.setVisibility(View.GONE);

        if (myRef != null && valueEventListener != null) {
            myRef.removeEventListener(valueEventListener);
        }

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(getContext(), "Lỗi: Không tìm thấy dữ liệu của người dùng", Toast.LENGTH_SHORT).show();
            return view;
        }

        String uidUser = currentUser.getUid();
        myRef = FirebaseDatabase.getInstance().getReference("authUsers").child(uidUser).child("isAdmin");
        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;
                Boolean isAdmin = snapshot.getValue(Boolean.class);
                if (isAdmin != null && isAdmin) {
                    adminContent.setVisibility(View.VISIBLE);
                    noPermissionLayout.setVisibility(View.GONE);
                    myRef = FirebaseDatabase.getInstance().getReference("authUsers");
                    adapter = new CustomUserManagement(requireContext(), R.layout.custom_listview_user_management, userList);
                    lvUserManagement.setAdapter(adapter);
                    usernameList.clear();
                    searchName = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, usernameList);
                    autoCompleteSearch.setAdapter(searchName);
                    autoCompleteSearch.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                        @Override
                        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                            String selectUsername = (String) parent.getItemAtPosition(position);
                            List<User> filteredName = new ArrayList<>();
                            for (User user : userList) {
                                if (user.getUsername().equalsIgnoreCase(selectUsername)) {
                                    filteredName.add(user);
                                }
                            }
                            adapter = new CustomUserManagement(requireContext(), R.layout.custom_listview_user_management, filteredName);
                            lvUserManagement.setAdapter(adapter);
                        }
                    });

                    autoCompleteSearch.addTextChangedListener(new TextWatcher() {
                        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                        @Override
                        public void onTextChanged(CharSequence s, int start, int before, int count) {
                            String searchText = s.toString().trim().toLowerCase();
                            List<User> filteredList = new ArrayList<>();

                            if (searchText.isEmpty()) {
                                filteredList.addAll(userList);
                            }
                            else {
                                for (User user : userList) {
                                    if (user.getUsername().toLowerCase().contains(searchText)) {
                                        filteredList.add(user);
                                    }
                                }
                            }

                            adapter = new CustomUserManagement(requireContext(), R.layout.custom_listview_user_management, filteredList);
                            lvUserManagement.setAdapter(adapter);
                        }
                        @Override public void afterTextChanged(Editable s) {}
                    });

                    FirebaseDatabase database = FirebaseDatabase.getInstance();
                    myRef = database.getReference("authUsers");
                    myRef.addChildEventListener(new ChildEventListener() {
                        @Override
                        public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                            String username = snapshot.child("username").getValue(String.class);
                            String mail = snapshot.child("mail").getValue(String.class);
                            Boolean role = snapshot.child("isAdmin").getValue(Boolean.class);
                            Boolean status = snapshot.child("status").getValue(Boolean.class);
                            String joinedDate = snapshot.child("creationTime").getValue(String.class);
                            String lastLogin = snapshot.child("lastSignInTime").getValue(String.class);

                            if (username == null || mail == null || role == null || status == null || joinedDate == null || lastLogin == null) {
                                return;
                            }

                            User user = new User(username, mail, role, status, joinedDate, lastLogin);
                            userList.add(user);
                            usernameList.add(username);
                            adapter.notifyDataSetChanged();
                        }
                        @Override public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}
                        @Override public void onChildRemoved(@NonNull DataSnapshot snapshot) {}
                        @Override public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}
                        @Override public void onCancelled(@NonNull DatabaseError error) {}
                    });

                }
                else {
                    adminContent.setVisibility(View.GONE);
                    noPermissionLayout.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        myRef.addValueEventListener(valueEventListener);
        return view;
    }
}
