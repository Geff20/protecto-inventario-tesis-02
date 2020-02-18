package com.cbx.inventario.ui;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;


public class UtilitiesCollectionPagerAdapter extends FragmentPagerAdapter {

    public UtilitiesCollectionPagerAdapter(FragmentManager fm) {
        super(fm);
    }

    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new FragmentSetting();
            case 1:
                return new FragmentScanDemo();
            case 2:
                return new FragmentCommunication();
            default:
                return null;
        }
    }

    @Override
    public int getCount() {
        return 3;
    }
}
