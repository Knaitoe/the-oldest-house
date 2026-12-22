package io.github.knaitoe.theoldesthouse.gametest;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;

/** 0.4.826: what one of the game's own classes writes to the log while a case goes on: a complaint there is one a server's owner reads. */
final class HeardInTheLog extends AbstractAppender implements AutoCloseable {
    final List<String> lines=new CopyOnWriteArrayList<>();
    private final Logger logger;
    HeardInTheLog(Class<?> who){
        super("heard_"+who.getSimpleName(),null,null,true,Property.EMPTY_ARRAY);
        logger=(Logger)LogManager.getLogger(who);start();logger.addAppender(this);
    }
    @Override public void append(LogEvent said){lines.add(said.getLevel()+" "+said.getMessage().getFormattedMessage());}
    @Override public void close(){logger.removeAppender(this);stop();}
}
