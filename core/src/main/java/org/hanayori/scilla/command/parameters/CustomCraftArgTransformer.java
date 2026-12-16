package org.hanayori.scilla.command.parameters;

import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.hanayori.aster.command.CommandException;
import org.hanayori.aster.command.ParameterType;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.api.customitem.CustomItem;
import org.hanayori.scilla.api.customitem.ICustomItemRegistry;

import java.util.Collection;

@Service
@RequiredArgsConstructor
public class CustomCraftArgTransformer implements ParameterType<CustomItem> {

    private final ICustomItemRegistry customItemRegistry;

    @Override
    public CustomItem parse(CommandSender sender, String input) {
        CustomItem customItem = customItemRegistry.getCustomItems().get(input);
        if (customItem == null) {
            throw new CommandException("No custom-item with the name " + input + " found.");
        }

        return customItem;
    }

    @Override
    public Collection<String> suggest(CommandSender sender) {
        return customItemRegistry.getCustomItems().keySet().stream().toList();
    }
}
