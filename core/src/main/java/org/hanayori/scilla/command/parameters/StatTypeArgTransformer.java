package org.hanayori.scilla.command.parameters;

import org.bukkit.command.CommandSender;
import org.hanayori.aster.command.CommandException;
import org.hanayori.aster.command.ParameterType;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.profile.StatType;

import java.util.Arrays;
import java.util.Collection;

@Service
public class StatTypeArgTransformer implements ParameterType<StatType> {

    @Override
    public StatType parse(CommandSender sender, String input) {
        StatType statType = StatType.get(input);
        if (statType == null) {
            throw new CommandException("No stats with the name " + input + " found.");
        }

        return statType;
    }

    @Override
    public Collection<String> suggest(CommandSender sender) {
        return Arrays.stream(StatType.values()).map(StatType::getData).toList();
    }
}
