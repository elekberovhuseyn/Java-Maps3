package com.huseynelekber.javamaps3.view;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;
import com.huseynelekber.javamaps3.R;
import com.huseynelekber.javamaps3.databinding.ActivityMapsBinding;
import com.huseynelekber.javamaps3.model.Place;
import com.huseynelekber.javamaps3.roomdb.PlaceDao;
import com.huseynelekber.javamaps3.roomdb.Placedatabase;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback , GoogleMap.OnMapLongClickListener {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;

    ActivityResultLauncher<String> permissionLauncher;
    LocationManager locationManager;
    LocationListener locationListener;
    SharedPreferences sharedPreferences;
    boolean info;
    Double selectedLatitude;
    Double selectedLongitude;

    Placedatabase db;
    PlaceDao placeDao;
    Place selectedplace;
    private CompositeDisposable compositeDisposable = new CompositeDisposable();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);


    sharedPreferences = this.getSharedPreferences("com.huseynelekber.javamaps3", MODE_PRIVATE);
    info = false;

    db = Room.databaseBuilder(getApplicationContext(), Placedatabase.class , "Places").build();
    placeDao = db.placeDao();

    registerLauncher();

    selectedLatitude = 0.0;
    selectedLongitude = 0.0;

    }


    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setOnMapLongClickListener(this);


        Intent intent = getIntent();
        String information = intent.getStringExtra("information");
        if (information.equals("new")){

            binding.savebuttuon.setVisibility(View.VISIBLE);
            binding.deletebutton.setVisibility(View.GONE);
            locationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);
            locationListener = new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {

                    info = sharedPreferences.getBoolean("info" , false);
                    if (!info){
                        LatLng latLng = new LatLng(location.getLatitude() , location.getLongitude());
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng , 17));
                        mMap.addMarker(new MarkerOptions().position(latLng));
                        sharedPreferences.edit().putBoolean("info" , true).apply();
                    }

                }
            };
            if (ContextCompat.checkSelfPermission(MapsActivity.this , Manifest.permission.ACCESS_FINE_LOCATION )!= PackageManager.PERMISSION_GRANTED){
                if (ActivityCompat.shouldShowRequestPermissionRationale(MapsActivity.this , Manifest.permission.ACCESS_FINE_LOCATION)){
                    Snackbar.make(binding.getRoot(), "Permission needed for the map", Snackbar.LENGTH_INDEFINITE).setAction("Give permission", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            //request permission
                            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
                        }
                    }).show();
                }else{
                    //request permission
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
                }
            }else {
                //permission granted
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);

                Location lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (lastLocation != null){
                    LatLng lastuserlocation = new LatLng(lastLocation.getLatitude(), lastLocation.getLongitude());
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lastuserlocation , 17));
                }


            }
        }else {
            mMap.clear();

            selectedplace = (Place) intent.getSerializableExtra("place");
            LatLng latLng = new LatLng(selectedplace.latitude , selectedplace.longitude);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng , 17));
            mMap.addMarker(new MarkerOptions().position(latLng).title(selectedplace.name));

            binding.editTextText.setText(selectedplace.name);
            binding.savebuttuon.setVisibility(View.GONE);
            binding.deletebutton.setVisibility(View.VISIBLE);

        }

    }
    private void registerLauncher(){
        permissionLauncher= registerForActivityResult(new ActivityResultContracts.RequestPermission(), new ActivityResultCallback<Boolean>() {
            @Override
            public void onActivityResult(Boolean result) {
                if (result) {
                    //permission granted
                    if (ContextCompat.checkSelfPermission(MapsActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
                        Location lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                        if (lastLocation != null) {
                            LatLng lastuserlocation = new LatLng(lastLocation.getLatitude(), lastLocation.getLongitude());
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lastuserlocation, 17));

                        }

                    }
                } else {
                        Snackbar.make(binding.getRoot(), "Permission needed for the map", Snackbar.LENGTH_INDEFINITE).setAction("Give permission", new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                //request permission
                                permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
                            }
                        }).show();
                    }
                }

        });
    }

    @Override
    public void onMapLongClick(@NonNull LatLng latLng) {
        mMap.clear();
        mMap.addMarker(new MarkerOptions().position(latLng));

        selectedLongitude = latLng.longitude;
        selectedLatitude = latLng.latitude;
    }

    public void save(View view ) {
        Place place = new Place(binding.editTextText.getText().toString(), selectedLatitude, selectedLongitude);

        compositeDisposable.add(placeDao.insert(place)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(MapsActivity.this::handleresponse)
        );
    }

        private void handleresponse(){
            Intent intent = new Intent(MapsActivity.this , MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        }


   public void delete(View view){
        compositeDisposable.add(placeDao.delete(selectedplace)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(MapsActivity.this :: handleresponse)
        );


    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        compositeDisposable.clear();
    }
}
