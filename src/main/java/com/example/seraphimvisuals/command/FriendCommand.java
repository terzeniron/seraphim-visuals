package com.example.seraphimvisuals.command;

import com.example.seraphimvisuals.client.gui.FriendManagerScreen;
import com.example.seraphimvisuals.friend.FriendManager;
import net.minecraft.client.MinecraftClient;

public class FriendCommand extends Command {
    public FriendCommand() {
        super("friend", "Manage friends", ".friend [help | list | clear | add | remove | alias | nick]");
    }

    @Override
    public void execute(String[] args) {
        if (args.length == 0) {
            MinecraftClient.getInstance().execute(() -> MinecraftClient.getInstance().setScreen(new FriendManagerScreen()));
            return;
        }

        FriendManager friends = FriendManager.INSTANCE;
        String subCommand = args[0].toLowerCase();
        switch (subCommand) {
            case "help":
                CommandManager.addChatMessage("§dFriend System Help:");
                CommandManager.addChatMessage("§7.friend §f- Open Friend GUI");
                CommandManager.addChatMessage("§7.friend help §f- Show this help message");
                CommandManager.addChatMessage("§7.friend list §f- List all friends (alias, nickname, added)");
                CommandManager.addChatMessage("§7.friend add <name> §f- Add a friend");
                CommandManager.addChatMessage("§7.friend remove <name> §f- Remove a friend");
                CommandManager.addChatMessage("§7.friend clear §f- Remove all friends");
                CommandManager.addChatMessage("§7.friend alias <name> <alias...> §f- Set alias (empty clears it)");
                CommandManager.addChatMessage("§7.friend nick <name> <nick...> §f- Set in-game nickname");
                break;
            case "list":
                if (friends.getFriends().isEmpty()) {
                    CommandManager.addChatMessage("You have no friends added.");
                } else {
                    CommandManager.addChatMessage("§dFriends list (" + friends.getFriends().size() + "):");
                    friends.getSortedFriends().forEach(name -> CommandManager.addChatMessage(
                        "§f" + name + " §7[alias: §f" + friends.getAlias(name)
                            + "§7, nick: §f" + friends.getNicknameOrName(name)
                            + "§7, added: §f" + friends.getAddedAt(name) + "§7]"
                    ));
                }
                break;
            case "clear":
                friends.clearFriends();
                CommandManager.addChatMessage("All friends removed.");
                break;
            case "add":
                if (args.length < 2) {
                    CommandManager.addChatMessage("Usage: .friend add <name>");
                    return;
                }
                friends.addFriend(args[1]);
                CommandManager.addChatMessage("Added " + args[1] + " to friends.");
                break;
            case "remove":
                if (args.length < 2) {
                    CommandManager.addChatMessage("Usage: .friend remove <name>");
                    return;
                }
                friends.removeFriend(args[1]);
                CommandManager.addChatMessage("Removed " + args[1] + " from friends.");
                break;
            case "alias":
            case "nick":
                if (args.length < 2) {
                    CommandManager.addChatMessage("Usage: .friend " + subCommand + " <name> [value]");
                    return;
                }
                StringBuilder value = new StringBuilder();
                for (int i = 2; i < args.length; i++) {
                    if (i > 2) {
                        value.append(' ');
                    }
                    value.append(args[i]);
                }
                String text = value.toString();
                if (subCommand.equals("alias")) {
                    friends.setAlias(args[1], text);
                    CommandManager.addChatMessage("Alias for " + args[1] + " set to: " + text);
                } else {
                    friends.setNickname(args[1], text);
                    CommandManager.addChatMessage("Nickname for " + args[1] + " set to: " + text);
                }
                break;
            default:
                CommandManager.addChatMessage("Unknown subcommand. Type .friend help for list.");
        }
    }
}
