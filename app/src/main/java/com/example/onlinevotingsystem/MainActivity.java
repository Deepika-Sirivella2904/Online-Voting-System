package com.example.onlinevotingsystem;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.onlinevotingsystem.adapters.CandidateAdapter;
import com.example.onlinevotingsystem.models.Candidate;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import android.content.Intent;

public class MainActivity extends AppCompatActivity implements OnVoteClickListener{
    private String selectedCandidateId;
    private RecyclerView candidatesRecyclerView;
    private CandidateAdapter candidateAdapter;
    private List<Candidate> candidateList;
    private DatabaseReference candidatesRef;
    private FirebaseAuth mAuth;
    private Button btnSubmitVote;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();


        if (currentUser == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        btnSubmitVote = findViewById(R.id.btnSubmitVote);
        btnLogout = findViewById(R.id.btnLogout);

        candidatesRecyclerView = findViewById(R.id.candidatesRecyclerView);
        candidatesRef = FirebaseDatabase.getInstance().getReference("candidates");

        candidatesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        candidateList = new ArrayList<>();
        candidateAdapter = new CandidateAdapter(candidateList);
        candidatesRecyclerView.setAdapter(candidateAdapter);

        fetchCandidates();
        btnSubmitVote.setOnClickListener(v -> {
            if (selectedCandidateId != null) {
                Toast.makeText(this, "Vote for " + selectedCandidateId + " submitted!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please select a candidate first.", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });


        btnSubmitVote.setEnabled(false);
    }
    public void onVoteClick(String candidateId) {
        selectedCandidateId = candidateId;
        // You can also enable/disable the submit button here
        btnSubmitVote.setEnabled(true);
        Toast.makeText(this, "Selected: " + candidateId, Toast.LENGTH_SHORT).show();
    }
    private void fetchCandidates() {
        candidatesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                candidateList.clear(); // Clear old data
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Candidate candidate = snapshot.getValue(Candidate.class);
                    if (candidate != null) {
                        // Set the candidate ID from the key
                        candidate.setCandidateId(snapshot.getKey());
                        candidateList.add(candidate);
                    }
                }
                candidateAdapter.setCandidateList(candidateList);
                candidateAdapter.notifyDataSetChanged(); // Update the adapter
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(MainActivity.this, "Failed to load candidates.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}