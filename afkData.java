package org_example.playerAFK;


public class afkData {
    //public
    afkData(){
        m_isAfk = false;
        m_timeStamp = System.currentTimeMillis() / 1000L;
        m_playerName = "";
    }

    afkData(String playerName){
        m_isAfk = false;
        m_timeStamp = System.currentTimeMillis() / 1000L;
        m_playerName = playerName;
    }

    public boolean getIsAfk(){
        return m_isAfk;
    }
    public long getTimeStamp(){
        return m_timeStamp;
    }
    public String getPlayerName(){
        return m_playerName;
    }

    public void setIsAfk(boolean b){
        m_isAfk = b;
    }
    public void setTimeStamp(long timeStamp){
        m_timeStamp = timeStamp;
    }


    //private
    private boolean m_isAfk;
    private long m_timeStamp; //stores unix timestamp
    private final String m_playerName;

}
