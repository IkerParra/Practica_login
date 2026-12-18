package com.example.freshmarket;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.freshmarket.database.FreshMarketDbHelper;
import com.example.freshmarket.ui.fragments.CarritoFragment;
import com.example.freshmarket.ui.fragments.CatalogoFragment;
import com.example.freshmarket.ui.fragments.PedidosFragment;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private FreshMarketDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new FreshMarketDbHelper(this);
        bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment;
            if (id == R.id.nav_catalogo) {
                fragment = new CatalogoFragment();
            } else if (id == R.id.nav_carrito) {
                fragment = new CarritoFragment();
            } else if (id == R.id.nav_pedidos) {
                fragment = new PedidosFragment();
            } else {
                return false;
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            return true;
        });

        // Pantalla inicial: Catálogo (solo la primera vez, no al rotar la pantalla)
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_catalogo);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarBadgeCarrito();
    }

    /** Lo llaman los fragments cuando cambia el carrito (añadir, borrar, confirmar pedido). */
    public void actualizarBadgeCarrito() {
        int unidades = dbHelper.contarUnidades();
        BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_carrito);
        if (unidades > 0) {
            badge.setNumber(unidades);
            badge.setVisible(true);
        } else {
            badge.clearNumber();
            badge.setVisible(false);
        }
    }
}
