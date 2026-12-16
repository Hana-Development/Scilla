package org.hanayori.scilla.command.parameters;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandException;
import org.hanayori.aster.command.ParameterType;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.ProfileService;

import java.util.Collection;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProfileArgTransformer implements ParameterType<Profile> {

    private final ProfileService profileService;

    @Override
    public Profile parse(CommandSender sender, String input) {
        Player player =
                (sender instanceof Player && input.equalsIgnoreCase("self")) ? (Player) sender : Bukkit.getPlayer(input);

        if (player != null) {
            return profileService.getProfile(player.getUniqueId());
        }

        Optional<Profile> profileOpt = profileService.findByName(input).join();

        return profileOpt.orElseThrow(() -> new CommandException("No player with the name " + input + " found."));
    }

    @Override
    public Collection<String> suggest(CommandSender sender) {
        return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
    }
}
