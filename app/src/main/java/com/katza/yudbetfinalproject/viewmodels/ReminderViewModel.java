package com.katza.yudbetfinalproject.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.katza.yudbetfinalproject.repositories.ReminderRepository;

public class ReminderViewModel extends AndroidViewModel {
    private final ReminderRepository repository = new ReminderRepository();
    private final MutableLiveData<String> statusMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> needExactAlarmPermission = new MutableLiveData<>(false);

    public ReminderViewModel(@NonNull Application application){
        super(application);
    }

    public LiveData<String> getStatusMessage() {
        return statusMessage;
    }
    public LiveData<Boolean> getNeedExactAlarmPermission() {
        return needExactAlarmPermission;
    }
    public void clearPermissionFlag(){
        needExactAlarmPermission.setValue(false);
    }
    public void scheduleAlbumReminder(long triggerAtMillis, String albumName){
        if(triggerAtMillis<=System.currentTimeMillis()){
            statusMessage.setValue("Please choose a future time");
            return;
        }
        if(!repository.canScheduleExactAlarms(getApplication())){
            needExactAlarmPermission.setValue(true);
            statusMessage.setValue("Please allow Alarm & Reminders, then try again");
            return;
        }
        boolean success = repository.scheduleReminder(getApplication(), triggerAtMillis,albumName);
        if(success){
            statusMessage.setValue("Reminder set for " + albumName + "!");
        }else{
            statusMessage.setValue("Failed to schedule reminder");
        }
    }
}
