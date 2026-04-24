package com.example.bloodbank.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.bloodbank.R;
import com.example.bloodbank.activities.BloodRequestDetailActivity;
import com.example.bloodbank.adapters.BloodRequestAdapter;
import com.example.bloodbank.models.BloodRequest;
import com.example.bloodbank.models.User;
import com.example.bloodbank.repository.UserRepository;
import com.example.bloodbank.viewmodel.BloodRequestViewModel;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Fragment to display list of blood requests
 */
public class BloodRequestsListFragment extends Fragment {
    private static final String ARG_REQUEST_TYPE = "request_type";
    public static final String TYPE_ALL = "all";
    public static final String TYPE_MY_REQUESTS = "my_requests";

    private String requestType;
    private BloodRequestViewModel viewModel;
    private BloodRequestAdapter adapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private UserRepository userRepository;
    
    private String filterBloodGroup = null;
    private String filterCity = null;

    public static BloodRequestsListFragment newInstance(String requestType) {
        BloodRequestsListFragment fragment = new BloodRequestsListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_REQUEST_TYPE, requestType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            requestType = getArguments().getString(ARG_REQUEST_TYPE, TYPE_ALL);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_blood_requests_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        recyclerView = view.findViewById(R.id.recyclerView);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);

        // Initialize ViewModel and Repository
        viewModel = new ViewModelProvider(requireActivity()).get(BloodRequestViewModel.class);
        userRepository = UserRepository.getInstance();

        // Setup RecyclerView
        adapter = new BloodRequestAdapter(this::onRequestClick);
        recyclerView.setAdapter(adapter);
        
        // Load user location for distance calculation
        loadUserLocation();

        // Setup SwipeRefresh
        swipeRefreshLayout.setOnRefreshListener(this::loadRequests);

        // Observe ViewModel
        observeViewModel();

        // Load initial data
        loadRequests();
    }

    private void observeViewModel() {
        viewModel.getBloodRequests().observe(getViewLifecycleOwner(), requests -> {
            if (requests != null) {
                adapter.setBloodRequests(requests);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                swipeRefreshLayout.setRefreshing(isLoading);
            }
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void loadRequests() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

        if (requestType.equals(TYPE_MY_REQUESTS)) {
            if (currentUserId != null) {
                viewModel.loadUserBloodRequests(currentUserId);
            }
        } else {
            if (filterBloodGroup != null || filterCity != null) {
                viewModel.searchBloodRequests(filterBloodGroup, filterCity);
            } else {
                viewModel.loadActiveBloodRequests();
            }
        }
    }

    public void applyFilters(String bloodGroup, String city) {
        this.filterBloodGroup = bloodGroup;
        this.filterCity = city;
        loadRequests();
    }

    private void loadUserLocation() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
        
        if (currentUserId != null) {
            userRepository.getUserProfile(currentUserId, new UserRepository.GetUserCallback() {
                @Override
                public void onSuccess(User user) {
                    if (user != null && user.getLatitude() != 0 && user.getLongitude() != 0) {
                        adapter.setUserLocation(user.getLatitude(), user.getLongitude());
                    }
                }

                @Override
                public void onFailure(Exception e) {
                    // Silently fail - distance feature will just not be available
                }
            });
        }
    }

    private void onRequestClick(BloodRequest request) {
        // Navigate to request detail
        Intent intent = new Intent(requireContext(), BloodRequestDetailActivity.class);
        intent.putExtra("REQUEST_ID", request.getRequestId());
        startActivity(intent);
    }
}
