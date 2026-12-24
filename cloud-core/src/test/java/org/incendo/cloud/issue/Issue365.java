//
// MIT License
//
// Copyright (c) 2024 Incendo
//
// Permission is hereby granted, free of charge, to any person obtaining a copy
// of this software and associated documentation files (the "Software"), to deal
// in the Software without restriction, including without limitation the rights
// to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
// copies of the Software, and to permit persons to whom the Software is
// furnished to do so, subject to the following conditions:
//
// The above copyright notice and this permission notice shall be included in all
// copies or substantial portions of the Software.
//
// THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
// IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
// FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
// AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
// LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
// OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
// SOFTWARE.
//
package org.incendo.cloud.issue;

import java.util.concurrent.CompletionException;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.TestCommandSender;
import org.incendo.cloud.exception.NoPermissionException;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.permission.Permission;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test for https://github.com/Incendo/cloud/issues/365.
 */
class Issue365 {

    @Test
    void deniedPermissionMatchesAttemptedCommand() {
        // Arrange
        final CommandManager<TestCommandSender> manager = new CommandManager<TestCommandSender>(
                ExecutionCoordinator.simpleCoordinator(),
                cmd -> true
        ) {
            @Override
            public boolean hasPermission(final TestCommandSender sender, final String permission) {
                return sender.hasPermisison(permission);
            }
        };
        manager.command(manager.commandBuilder("command1")
                .permission("permission1")
                .handler(ctx -> {}));
        manager.command(manager.commandBuilder("command2")
                .permission("permission2")
                .handler(ctx -> {}));

        // Act
        final CompletionException exception1 = assertThrows(
                CompletionException.class,
                () -> manager.commandExecutor().executeCommand(new TestCommandSender(), "command1").join()
        );
        final CompletionException exception2 = assertThrows(
                CompletionException.class,
                () -> manager.commandExecutor().executeCommand(new TestCommandSender(), "command2").join()
        );

        // Assert
        assertThat(exception1).hasCauseThat().isInstanceOf(NoPermissionException.class);
        assertThat(exception2).hasCauseThat().isInstanceOf(NoPermissionException.class);
        final NoPermissionException first = (NoPermissionException) exception1.getCause();
        final NoPermissionException second = (NoPermissionException) exception2.getCause();
        assertThat(first.missingPermission()).isEqualTo(Permission.of("permission1"));
        assertThat(second.missingPermission()).isEqualTo(Permission.of("permission2"));
    }
}
