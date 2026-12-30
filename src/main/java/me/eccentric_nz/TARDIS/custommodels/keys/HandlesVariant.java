/*
 * Copyright (C) 2026 eccentric_nz
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package me.eccentric_nz.TARDIS.custommodels.keys;

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.NamespacedKey;

public enum HandlesVariant {

    HANDLES_COMMAND_COMEHERE(new NamespacedKey(TARDIS.plugin, "handles_command_comehere")),
    HANDLES_COMMAND_HIDE(new NamespacedKey(TARDIS.plugin, "handles_command_hide")),
    HANDLES_COMMAND_REBUILD(new NamespacedKey(TARDIS.plugin, "handles_command_rebuild")),
    HANDLES_COMMAND_SCAN(new NamespacedKey(TARDIS.plugin, "handles_command_scan")),
    HANDLES_COMMAND_TAKE_OFF(new NamespacedKey(TARDIS.plugin, "handles_command_take_off")),
    HANDLES_COMMAND_TRAVEL(new NamespacedKey(TARDIS.plugin, "handles_command_travel")),
    HANDLES_COMMAND_LAND(new NamespacedKey(TARDIS.plugin, "handles_command_land")),
    HANDLES_COMMAND_SAY(new NamespacedKey(TARDIS.plugin, "handles_command_say")),
    HANDLES_CONTROL_FOR(new NamespacedKey(TARDIS.plugin, "handles_control_for")),
    HANDLES_CONTROL_TO(new NamespacedKey(TARDIS.plugin, "handles_control_to")),
    HANDLES_CONTROL_DO(new NamespacedKey(TARDIS.plugin, "handles_control_do")),
    HANDLES_CONTROL_END(new NamespacedKey(TARDIS.plugin, "handles_control_end")),
    HANDLES_CONTROL_IF(new NamespacedKey(TARDIS.plugin, "handles_control_if")),
    HANDLES_CONTROL_ELSE(new NamespacedKey(TARDIS.plugin, "handles_control_else")),
    HANDLES_CONTROL_ELSE_IF(new NamespacedKey(TARDIS.plugin, "handles_control_else_if")),
    HANDLES_CONTROL_BREAK(new NamespacedKey(TARDIS.plugin, "handles_control_break")),
    HANDLES_EVENT_MATERIALISE(new NamespacedKey(TARDIS.plugin, "handles_event_materialise")),
    HANDLES_EVENT_DEMATERIALISE(new NamespacedKey(TARDIS.plugin, "handles_event_dematerialise")),
    HANDLES_EVENT_ARTRON(new NamespacedKey(TARDIS.plugin, "handles_event_artron")),
    HANDLES_EVENT_DEATH(new NamespacedKey(TARDIS.plugin, "handles_event_death")),
    HANDLES_EVENT_ENTER(new NamespacedKey(TARDIS.plugin, "handles_event_enter")),
    HANDLES_EVENT_EXIT(new NamespacedKey(TARDIS.plugin, "handles_event_exit")),
    HANDLES_EVENT_HADS(new NamespacedKey(TARDIS.plugin, "handles_event_hads")),
    HANDLES_EVENT_SIEGE_ON(new NamespacedKey(TARDIS.plugin, "handles_event_siege_on")),
    HANDLES_EVENT_SIEGE_OFF(new NamespacedKey(TARDIS.plugin, "handles_event_siege_off")),
    HANDLES_EVENT_LOG_OUT(new NamespacedKey(TARDIS.plugin, "handles_event_log_out")),
    HANDLES_NUMBER_ZERO(new NamespacedKey(TARDIS.plugin, "handles_number_zero")),
    HANDLES_NUMBER_ONE(new NamespacedKey(TARDIS.plugin, "handles_number_one")),
    HANDLES_NUMBER_TWO(new NamespacedKey(TARDIS.plugin, "handles_number_two")),
    HANDLES_NUMBER_THREE(new NamespacedKey(TARDIS.plugin, "handles_number_three")),
    HANDLES_NUMBER_FOUR(new NamespacedKey(TARDIS.plugin, "handles_number_four")),
    HANDLES_NUMBER_FIVE(new NamespacedKey(TARDIS.plugin, "handles_number_five")),
    HANDLES_NUMBER_SIX(new NamespacedKey(TARDIS.plugin, "handles_number_six")),
    HANDLES_NUMBER_SEVEN(new NamespacedKey(TARDIS.plugin, "handles_number_seven")),
    HANDLES_NUMBER_EIGHT(new NamespacedKey(TARDIS.plugin, "handles_number_eight")),
    HANDLES_NUMBER_NINE(new NamespacedKey(TARDIS.plugin, "handles_number_nine")),
    HANDLES_NUMBER_COIN(new NamespacedKey(TARDIS.plugin, "handles_number_coin")),
    HANDLES_NUMBER_RANDOM(new NamespacedKey(TARDIS.plugin, "handles_number_random")),
    HANDLES_OPERATOR_ASSIGNMENT(new NamespacedKey(TARDIS.plugin, "handles_operator_assignment")),
    HANDLES_OPERATOR_ADDITION(new NamespacedKey(TARDIS.plugin, "handles_operator_addition")),
    HANDLES_OPERATOR_SUBTRACTION(new NamespacedKey(TARDIS.plugin, "handles_operator_subtraction")),
    HANDLES_OPERATOR_MULTIPLICATION(new NamespacedKey(TARDIS.plugin, "handles_operator_multiplication")),
    HANDLES_OPERATOR_DIVISION(new NamespacedKey(TARDIS.plugin, "handles_operator_division")),
    HANDLES_OPERATOR_AND(new NamespacedKey(TARDIS.plugin, "handles_operator_and")),
    HANDLES_OPERATOR_OR(new NamespacedKey(TARDIS.plugin, "handles_operator_or")),
    HANDLES_OPERATOR_EQUALS(new NamespacedKey(TARDIS.plugin, "handles_operator_equals")),
    HANDLES_OPERATOR_NOT_EQUAL(new NamespacedKey(TARDIS.plugin, "handles_operator_not_equal")),
    HANDLES_OPERATOR_LESS_THAN(new NamespacedKey(TARDIS.plugin, "handles_operator_less_than")),
    HANDLES_OPERATOR_LESS_THAN_EQUAL(new NamespacedKey(TARDIS.plugin, "handles_operator_less_than_equal")),
    HANDLES_OPERATOR_GREATER_THAN(new NamespacedKey(TARDIS.plugin, "handles_operator_greater_than")),
    HANDLES_OPERATOR_GREATER_THAN_EQUAL(new NamespacedKey(TARDIS.plugin, "handles_operator_greater_than_equal")),
    HANDLES_OPERATOR_MODULO(new NamespacedKey(TARDIS.plugin, "handles_operator_modulo")),
    HANDLES_SELECTOR_TIME_LORD(new NamespacedKey(TARDIS.plugin, "handles_selector_time_lord")),
    HANDLES_SELECTOR_COMPANIONS(new NamespacedKey(TARDIS.plugin, "handles_selector_companions")),
    HANDLES_SELECTOR_TARDIS(new NamespacedKey(TARDIS.plugin, "handles_selector_tardis")),
    HANDLES_SELECTOR_DOOR(new NamespacedKey(TARDIS.plugin, "handles_selector_door")),
    HANDLES_SELECTOR_LIGHTS(new NamespacedKey(TARDIS.plugin, "handles_selector_lights")),
    HANDLES_SELECTOR_POWER(new NamespacedKey(TARDIS.plugin, "handles_selector_power")),
    HANDLES_SELECTOR_SIEGE(new NamespacedKey(TARDIS.plugin, "handles_selector_siege")),
    HANDLES_VARIABLE_VARIABLE(new NamespacedKey(TARDIS.plugin, "handles_variable_variable")),
    HANDLES_VARIABLE_X(new NamespacedKey(TARDIS.plugin, "handles_variable_x")),
    HANDLES_VARIABLE_Y(new NamespacedKey(TARDIS.plugin, "handles_variable_y")),
    HANDLES_VARIABLE_Z(new NamespacedKey(TARDIS.plugin, "handles_variable_z")),
    HANDLES_VARIABLE_OPEN(new NamespacedKey(TARDIS.plugin, "handles_variable_open")),
    HANDLES_VARIABLE_CLOSE(new NamespacedKey(TARDIS.plugin, "handles_variable_close")),
    HANDLES_VARIABLE_LOCK(new NamespacedKey(TARDIS.plugin, "handles_variable_lock")),
    HANDLES_VARIABLE_UNLOCK(new NamespacedKey(TARDIS.plugin, "handles_variable_unlock")),
    HANDLES_VARIABLE_ON(new NamespacedKey(TARDIS.plugin, "handles_variable_on")),
    HANDLES_VARIABLE_OFF(new NamespacedKey(TARDIS.plugin, "handles_variable_off")),
    HANDLES_VARIABLE_SHOW(new NamespacedKey(TARDIS.plugin, "handles_variable_show")),
    HANDLES_VARIABLE_REDSTONE(new NamespacedKey(TARDIS.plugin, "handles_variable_redstone")),
    HANDLES_VARIABLE_HOME(new NamespacedKey(TARDIS.plugin, "handles_variable_home")),
    HANDLES_VARIABLE_RECHARGER(new NamespacedKey(TARDIS.plugin, "handles_variable_recharger")),
    HANDLES_VARIABLE_FLYING(new NamespacedKey(TARDIS.plugin, "handles_variable_flying")),
    HANDLES_VARIABLE_LANDED(new NamespacedKey(TARDIS.plugin, "handles_variable_landed")),
    HANDLES_VARIABLE_HIDDEN(new NamespacedKey(TARDIS.plugin, "handles_variable_hidden")),
    HANDLES_VARIABLE_VISITOR(new NamespacedKey(TARDIS.plugin, "handles_variable_visitor"));

    private final NamespacedKey key;

    HandlesVariant(NamespacedKey key) {
        this.key = key;
    }

    public NamespacedKey getKey() {
        return key;
    }
}
