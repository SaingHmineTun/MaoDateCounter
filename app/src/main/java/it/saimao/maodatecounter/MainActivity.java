package it.saimao.maodatecounter;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.net.UrlQuerySanitizer;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;

import it.saimao.maodatecounter.databinding.ActivityHomeBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityHomeBinding binding;
    private static final int REQUEST_MALE_IMAGE = 1010;
    private static final int REQUEST_FEMALE_IMAGE = 1011;
    private static final int REQUEST_BACKGROUND_IMAGE = 1012;
    private LocalDate startDate;
    private boolean isDayOnly = true;

    private void initMenu() {
        binding.myMenu.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.mAbout) {
                    Intent it = new Intent(MainActivity.this, AboutActivity.class);
                    startActivity(it);
                    return true;
                } else if (item.getItemId() == R.id.mChangeBackground) {
                    Intent it = new Intent();
                    it.setAction(Intent.ACTION_OPEN_DOCUMENT);
                    it.setType("image/*"); // video/* | audio/*
                    startActivityForResult(it, REQUEST_BACKGROUND_IMAGE);
                    return true;
                } else if (item.getItemId() == R.id.mClearBackground) {
                    MiniDatabase.saveData(MainActivity.this, MiniDatabase.KEY_BACKGROUND_IMG, null);
                    reloadBackground();
                    return true;
                }
                return false;
            }
        });
    }

    private void reloadBackground() {
        String backgroundImgString = MiniDatabase.getData(this, MiniDatabase.KEY_BACKGROUND_IMG);
        if (!backgroundImgString.equals(MiniDatabase.KEY_BACKGROUND_IMG)) {
            Uri backgroundUrl = Uri.parse(backgroundImgString);
            changeBackground(backgroundUrl);
        } else {
            binding.getRoot().setBackground(null);
//            binding.getRoot().setBackgroundResource(R.drawable.);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initMenu();
        initAction();
        readDataFromSP();
    }




    private void readDataFromSP() {
        // Load Female Name
        String female = MiniDatabase.getData(this, MiniDatabase.KEY_FEMALE);
        binding.tvfemale.setText(female);
        // Load Male Name
        String male = MiniDatabase.getData(this, MiniDatabase.KEY_MALE);
        binding.tvmale.setText(male);
        // Load Date
        String dateString = MiniDatabase.getData(this, MiniDatabase.KEY_START_DATE);
        try {
            startDate = LocalDate.parse(dateString);
        } catch (DateTimeParseException e) {
            startDate = LocalDate.now();
        }
        updateUI();
        // Load Female Image
        String femaleImgString = MiniDatabase.getData(this, MiniDatabase.KEY_FEMALE_IMG);
        if (!femaleImgString.equals(MiniDatabase.KEY_FEMALE_IMG))
            binding.ivfemale.setImageURI(Uri.parse(femaleImgString));
        // Load Male Image
        String maleImgString = MiniDatabase.getData(this, MiniDatabase.KEY_MALE_IMG);
        if (!maleImgString.equals(MiniDatabase.KEY_MALE_IMG))
            binding.ivmale.setImageURI(Uri.parse(maleImgString));
        // Load Background Image
        reloadBackground();

    }

    private void initAction() {

//        binding.tvApp.setOnClickListener(v -> {
//            AlertDialog dialog = new AlertDialog.Builder(this)
//                    .setTitle("Date Counter Application")
//                    .setMessage("Developed by Sai Mao (TMK)")
//                    .setNegativeButton("Close", new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialogInterface, int i) {
//                            dialogInterface.dismiss();
//                        }
//                    })
//                    .create();
//            dialog.show();
//        });

        binding.tvmale.setOnClickListener(v -> {
            LinearLayout layout = new LinearLayout(this);
            EditText etInput = new EditText(this);
            etInput.setHint("Enter a name");
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(40, 20, 40, 20);
            etInput.setLayoutParams(params);
            layout.addView(etInput);

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setTitle("Input name for male")
                    .setView(layout)
                    .setNegativeButton("Close", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.dismiss();
                        }
                    })
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            String name = etInput.getText().toString();
                            binding.tvmale.setText(name);
                            MiniDatabase.saveData(MainActivity.this, MiniDatabase.KEY_MALE, name); // save male name into sp
                            dialogInterface.dismiss();
                        }
                    })
                    .create();
            dialog.show();

        });
        binding.tvfemale.setOnClickListener(v -> {
            LinearLayout layout = new LinearLayout(this);
            EditText etInput = new EditText(this);
            etInput.setHint("Enter a name");
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(40, 20, 40, 20);
            etInput.setLayoutParams(params);
            layout.addView(etInput);
            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setTitle("Input name for female")
                    .setView(layout)
                    .setNegativeButton("Close", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.dismiss();
                        }
                    })
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            String name = etInput.getText().toString();
                            binding.tvfemale.setText(name);
                            MiniDatabase.saveData(getApplicationContext(), MiniDatabase.KEY_FEMALE, name); // save data into sp
                            dialogInterface.dismiss();
                        }
                    })
                    .create();
            dialog.show();

        });

        binding.btDays.setOnClickListener(v -> {
            isDayOnly = !isDayOnly;
            updateUI();
        });

        binding.ivmale.setOnClickListener(view -> {
            Intent it = new Intent();
            it.setType("image/*");
            it.setAction(Intent.ACTION_OPEN_DOCUMENT);
            startActivityForResult(it, REQUEST_MALE_IMAGE);
        });

        binding.ivfemale.setOnClickListener(view -> {
            Intent it = new Intent();
            it.setType("image/*");
            it.setAction(Intent.ACTION_OPEN_DOCUMENT);
            startActivityForResult(it, REQUEST_FEMALE_IMAGE);
        });

        binding.btyear.setOnClickListener(v -> {
            DatePickerDialog dpDialog = new DatePickerDialog(this);
            dpDialog.setOnDateSetListener(new DatePickerDialog.OnDateSetListener() {
                @Override
                public void onDateSet(DatePicker datePicker, int year, int month, int day) {
                    startDate = LocalDate.of(year, month + 1, day);
                    MiniDatabase.saveData(MainActivity.this, MiniDatabase.KEY_START_DATE, startDate.toString());
                    updateUI();
                }
            });
            dpDialog.show();
        });
    }

    /*
    EpochDay => 1970
     */

    private void updateUI() {
        binding.btyear.setText(startDate.toString());
        binding.btDays.setText(isDayOnly ? calculateDayOnly() : calculateYearMonthDay());
    }

    private String calculateYearMonthDay() {
        Period howLong = Period.between(startDate, LocalDate.now());
        int years = howLong.getYears();
        int months = howLong.getMonths();
        int days = howLong.getDays();
        if (years == 0 && months == 0 && days == 0) {
            return "ဝၼ်းတေႇ";
        } else if (years == 0 && months == 0) {
            return days + " ဝၼ်း";
        } else if (months == 0 && days == 0) {
            return years + " ပီ";
        } else if (years == 0 && days == 0) {
            return months + " လိူၼ်";
        } else if (years == 0) {
            return months + " လိူၼ် " + days + " ဝၼ်း";
        } else if (months == 0) {
            return years + " ပီ " + days + " ဝၼ်း";
        } else if (days == 0) {
            return years + " ပီ " + months + " လိူၼ်";
        }
        return years + " ပီ, " + months + " လိူၼ် လႄႈ " + days + " ဝၼ်း";
    }

    private String calculateDayOnly() {

        long howLong = LocalDate.now().toEpochDay() - startDate.toEpochDay();
        return howLong + " ဝၼ်း";
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_MALE_IMAGE && resultCode == RESULT_OK && data != null) {
            var uri = data.getData();
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            binding.ivmale.setImageURI(uri);
            MiniDatabase.saveData(MainActivity.this, MiniDatabase.KEY_MALE_IMG, uri.toString());

        } else if (requestCode == REQUEST_FEMALE_IMAGE && resultCode == RESULT_OK && data != null) {
            binding.ivfemale.setImageURI(data.getData());
            getContentResolver().takePersistableUriPermission(data.getData(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
            MiniDatabase.saveData(MainActivity.this, MiniDatabase.KEY_FEMALE_IMG, data.getData().toString());

        } else if (requestCode == REQUEST_BACKGROUND_IMAGE && resultCode == RESULT_OK && data != null) {
            getContentResolver().takePersistableUriPermission(data.getData(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
            MiniDatabase.saveData(MainActivity.this, MiniDatabase.KEY_BACKGROUND_IMG, data.getData().toString());
            changeBackground(data.getData());
        }
    }

    private void changeBackground(Uri uri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
            Drawable drawable = new BitmapDrawable(getResources(), bitmap);
            binding.getRoot().setBackground(drawable);
        } catch (IOException e) {
            Toast.makeText(this, "Cannot change background image", Toast.LENGTH_SHORT).show();
        }
    }
}