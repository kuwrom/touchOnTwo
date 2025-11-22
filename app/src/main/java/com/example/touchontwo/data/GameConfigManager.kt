package com.example.touchontwo.data

import android.content.Context
import android.content.SharedPreferences
import android.graphics.PointF
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class GameConfigManager(context: Context) {
    private val prefs: SharedPreferences = 
        context.getSharedPreferences("game_configs", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    fun saveGameConfig(config: GameConfig) {
        val configs = getAllConfigs().toMutableList()
        val existingIndex = configs.indexOfFirst { it.id == config.id }
        
        if (existingIndex >= 0) {
            configs[existingIndex] = config
        } else {
            configs.add(config)
        }
        
        val json = gson.toJson(configs)
        prefs.edit().putString(KEY_CONFIGS, json).apply()
    }
    
    fun getAllConfigs(): List<GameConfig> {
        val json = prefs.getString(KEY_CONFIGS, null) ?: return emptyList()
        val type = object : TypeToken<List<GameConfig>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    fun getConfigForPackage(packageName: String): GameConfig? {
        return getAllConfigs().find { it.packageName == packageName && it.enabled }
    }
    
    fun deleteConfig(id: String) {
        val configs = getAllConfigs().toMutableList()
        configs.removeAll { it.id == id }
        val json = gson.toJson(configs)
        prefs.edit().putString(KEY_CONFIGS, json).apply()
    }
    
    fun toggleConfigEnabled(id: String) {
        val configs = getAllConfigs().toMutableList()
        val index = configs.indexOfFirst { it.id == id }
        if (index >= 0) {
            configs[index] = configs[index].copy(enabled = !configs[index].enabled)
            val json = gson.toJson(configs)
            prefs.edit().putString(KEY_CONFIGS, json).apply()
        }
    }
    
    companion object {
        private const val KEY_CONFIGS = "configs"
    }
}


