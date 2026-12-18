set KETTLE_HOME=%pentaho_isi%\configs\local
set carte="%pentaho_home%\Carte.bat"
echo Execute: %carte%
%carte% 127.0.0.1 8087 -u cluster -p cluster