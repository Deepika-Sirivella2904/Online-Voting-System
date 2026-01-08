package com.example.onlinevotingsystem.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.onlinevotingsystem.R;
import com.example.onlinevotingsystem.models.Candidate;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import android.app.Activity;
import androidx.annotation.Nullable;
import java.util.List;
import com.example.onlinevotingsystem.models.Vote;
import android.graphics.Color;

public class CandidateAdapter extends RecyclerView.Adapter<CandidateAdapter.CandidateViewHolder> {

    private List<Candidate> candidateList;


    public CandidateAdapter(List<Candidate> candidateList) {
        this.candidateList = candidateList;
    }

    @NonNull
    @Override
    public CandidateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_candidate, parent, false);
        return new CandidateViewHolder(view);
    }


    public void onBindViewHolder(@NonNull CandidateViewHolder holder, int position) {
        Candidate candidate = candidateList.get(position);

        // Set candidate details
        holder.candidateName.setText(candidate.getName());
        holder.candidateParty.setText(candidate.getParty());

        // Corrected: Set the vote count text
        holder.candidateVotes.setText(candidate.getVoteCount() + " votes");

        Glide.with(holder.candidateImage.getContext())
                .load(candidate.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.candidateImage);

        // Get the current user
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            DatabaseReference votesRef = FirebaseDatabase.getInstance().getReference("votes");

            // Check if the user has already voted
            votesRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        // Check if the current candidate is the one the user voted for
                        String votedCandidateId = snapshot.child("candidateId").getValue(String.class);
                        if (votedCandidateId != null && votedCandidateId.equals(candidate.getCandidateId())) {
                            // Correct: This is the candidate the user voted for, update the UI accordingly
                            holder.voteButton.setEnabled(false);
                            holder.voteButton.setText("Voted");
                            holder.voteButton.setBackgroundColor(Color.parseColor("#4CAF50")); // Green color
                        } else {
                            // Correct: User has voted for a different candidate, so this button is disabled
                            holder.voteButton.setEnabled(false);
                            holder.voteButton.setText("Voted");
                            holder.voteButton.setBackgroundColor(Color.LTGRAY); // Gray color
                        }
                    } else {
                        // Correct: User has not voted, enable the button
                        holder.voteButton.setEnabled(true);
                        holder.voteButton.setText("Vote");
                        holder.voteButton.setBackgroundColor(Color.parseColor("#3F51B5")); // Blue color

                        holder.voteButton.setOnClickListener(v -> {
                            // Your existing vote transaction logic here
                            DatabaseReference candidateRef = FirebaseDatabase.getInstance().getReference("candidates").child(candidate.getCandidateId());
                            candidateRef.runTransaction(new Transaction.Handler() {
                                @NonNull
                                @Override
                                public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                                    Integer currentVotes = mutableData.child("voteCount").getValue(Integer.class);
                                    if (currentVotes == null) {
                                        mutableData.child("voteCount").setValue(1);
                                    } else {
                                        mutableData.child("voteCount").setValue(currentVotes + 1);
                                    }
                                    return Transaction.success(mutableData);
                                }
                                // Corrected onComplete method
                                @Override
                                public void onComplete(@Nullable DatabaseError databaseError, boolean committed, @Nullable DataSnapshot dataSnapshot) {
                                    if (committed) {
                                        // This means the vote count was successfully incremented.
                                        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                                        if (currentUser != null) {
                                            DatabaseReference votesRef = FirebaseDatabase.getInstance().getReference("votes");
                                            votesRef.child(currentUser.getUid()).setValue(candidate.getCandidateId())
                                                    .addOnSuccessListener(aVoid -> {
                                                        // This block executes ONLY if the vote record was written successfully.
                                                        holder.voteButton.setEnabled(false);
                                                        holder.voteButton.setText("Voted");
                                                        holder.voteButton.setBackgroundColor(Color.parseColor("#4CAF50")); // Green
                                                        Toast.makeText(holder.itemView.getContext(), "Your vote for " + candidate.getName() + " has been cast!", Toast.LENGTH_SHORT).show();

                                                        // This is the new, simple line to finish the current page
                                                        //((Activity) holder.itemView.getContext()).finish();
                                                    })
                                                    .addOnFailureListener(e -> {
                                                        // This block executes if the vote record failed (e.g., duplicate vote).
                                                        Toast.makeText(holder.itemView.getContext(), "Vote failed. " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                    });
                                        }
                                    } else {
                                        // The transaction itself failed for some reason.
                                        Toast.makeText(holder.itemView.getContext(), "Vote failed. Please try again.", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                        });
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(holder.itemView.getContext(), "Error checking vote status.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return candidateList.size();
    }

    public void setCandidateList(List<Candidate> newCandidateList) {
        this.candidateList = newCandidateList;
        notifyDataSetChanged();
    }

    static class CandidateViewHolder extends RecyclerView.ViewHolder {
        ImageView candidateImage;
        TextView candidateName;
        TextView candidateParty;
        Button voteButton;
        TextView candidateVotes;

        CandidateViewHolder(@NonNull View itemView) {
            super(itemView);
            candidateImage = itemView.findViewById(R.id.candidateImage);
            candidateName = itemView.findViewById(R.id.candidateName);
            candidateParty = itemView.findViewById(R.id.candidateParty);
            voteButton = itemView.findViewById(R.id.btnVote);
            candidateVotes = itemView.findViewById(R.id.candidateVotes);

        }
    }
}